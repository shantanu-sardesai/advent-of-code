#!/usr/bin/env bash
# Idempotent project setup. Safe to run any number of times: each step checks
# the current state first and only acts if something is missing or different.
#
# - Installs babashka (`bb`) and clj-kondo if they're missing.
# - Enables the versioned git pre-commit hook (`.githooks/`), which runs
#   `bb check` (formatting + lint) before every commit.
# - Runs `bb check` once and reports any issues. This is informational and
#   doesn't make setup fail.
# - Doubles as a doctor: warns about missing tools such as `clojure` and `jank`.
#
# Intentionally doesn't install the Clojure dialects themselves (`clojure`,
# `jank`). That's left up to the user.
#
# Usage: ./setup.sh [--no-check]

set -euo pipefail

# at the top, replacing the cd line
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
if ROOT="$(git -C "$SCRIPT_DIR" rev-parse --show-toplevel 2>/dev/null)"; then
  IN_GIT=1
else
  ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
  IN_GIT=0
fi
cd "$ROOT"

RUN_CHECK=1
[ "${1:-}" = "--no-check" ] && RUN_CHECK=0

HOOKS_DIR=".githooks"
BB_DIR="${BB_INSTALL_DIR:-$HOME/.local/bin}"

info() { printf '\033[1;36m==\033[0m %s\n' "$*"; }
ok()   { printf '\033[1;32m ok\033[0m %s\n' "$*"; }
warn() { printf '\033[1;33mwarning:\033[0m %s\n' "$*" >&2; }
die()  { printf '\033[1;31merror:\033[0m %s\n' "$*" >&2; exit 1; }

have() { command -v "$1" >/dev/null 2>&1; }

# ------------------------------------------------------------------ babashka

install_bb() {
  if have brew; then
    brew install borkdude/brew/babashka
    return
  fi
  have curl || die "Need either Homebrew or curl to install babashka."

  local tmp
  tmp="$(mktemp -d)"
  trap 'rm -rf "$tmp"' RETURN
  mkdir -p "$BB_DIR"
  curl -fsSL https://raw.githubusercontent.com/babashka/babashka/master/install \
    -o "$tmp/install-bb"
  chmod +x "$tmp/install-bb"
  "$tmp/install-bb" --dir "$BB_DIR"
}

# Previous runs may have installed bb somewhere that isn't on PATH yet.
case ":$PATH:" in
  *":$BB_DIR:"*) ;;
  *) [ -x "$BB_DIR/bb" ] && export PATH="$BB_DIR:$PATH" ;;
esac

if have bb; then
  ok "babashka present ($(bb --version))"
else
  info "Installing babashka"
  install_bb
  case ":$PATH:" in
    *":$BB_DIR:"*) ;;
    *) [ -x "$BB_DIR/bb" ] && export PATH="$BB_DIR:$PATH" ;;
  esac
  have bb || die "babashka install finished but 'bb' was not found."
  case ":$PATH:" in
    *":$BB_DIR:"*) ;;
    *) warn "$BB_DIR is not on your PATH permanently; add it to your shell profile." ;;
  esac
fi

# ------------------------------------------------------------ other tooling

have clojure && ok "clojure present" \
  || warn "'clojure' CLI not found; run/test/fmt tasks need it (https://clojure.org/guides/install_clojure)."
have jank && ok "jank present" \
  || warn "'jank' not found; the jank tasks need it."

if have clj-kondo; then
  ok "clj-kondo present"
elif have brew; then
  info "Installing clj-kondo"
  brew install borkdude/brew/clj-kondo
else
  warn "clj-kondo binary not found; 'bb lint' will use the slower JVM alias."
fi

# ---------------------------------------------------------------- git hooks

if [ "$IN_GIT" -eq 0 ]; then
  warn "Not a git repository; skipping hook installation."
else
  [ -f "$HOOKS_DIR/pre-commit" ] || die "$HOOKS_DIR/pre-commit is missing."
  if [ ! -x "$HOOKS_DIR/pre-commit" ]; then chmod +x "$HOOKS_DIR/pre-commit"; fi

  current="$(git config --local --get core.hooksPath || true)"
  if [ "$current" = "$HOOKS_DIR" ]; then
    ok "git hooks already enabled"
  else
    if [ -n "$current" ]; then
      warn "core.hooksPath was '$current'; replacing it with '$HOOKS_DIR'."
    fi
    git config --local core.hooksPath "$HOOKS_DIR"
    ok "git hooks enabled ($HOOKS_DIR)"
  fi
fi

# -------------------------------------------------------------- first check

# Informational only: setup's own success must not depend on the code's lint
# state, or reruns could flip between pass and fail with nothing changed.
if [ "$RUN_CHECK" -eq 1 ]; then
  info "Running checks (bb check)"
  if bb check; then
    ok "checks passed"
  else
    warn "checks reported issues. Run 'bb fmt' and 'bb lint'."
  fi
fi

info "Setup complete."
