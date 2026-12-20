# Advent of Code

Just me solving the Advent of Code puzzles using different Clojure dialects. The
goal is to discover bugs (if any) in the ClojureNative compiler so that I can
fix them and discover the edges of cross platform programming in Clojure.

### Prerequisites

I use [Babashka tasks](https://book.babashka.org/#tasks) to run the puzzles &
their corresponding tests. You will need to install Babashka (`bb`) to run the scripts
I've written. Check the quick links below on how to install Babashka.

Once you have checked-out this repository run:

```sh
# Idempotent: safe to re-run at any time.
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
./bin/setup.sh

# Skip the initial `bb check`:
./bin/setup.sh --no-check
```

Additionally, you'll need to provide the input data for each day's puzzle in the
appropriate [`res/year_.*` directory](./res). The input file must follow the same
naming convention as the corresponding source file.

For example, to run the solution for Day 5 of the 2023 puzzles, place your input
data in `res/year_2023/day_05.txt` (including the `0` padding for the day).

### Commands

> [!NOTE]
> Currently, only Clojure & ClojureNative scripts are supported. I'll eventually
> add support for the remaining dialects.
>
> The syntax for running a specific dialect will be `<subcommand>:<dialect>`,
> while running `<subcommand>` without a dialect will execute it for all supported
> dialects.

#### Tasks

```sh
bb tasks
```

The following tasks are available:

```txt
watch:clj      Watch files and re-run the affected clj tests.
run:clj        Run clj puzzles: [day] [year]. No args runs every day of the current year.
test:clj       Run clj tests: [day] [year]. No args runs every day of the current year.
run:all:clj    Run clj puzzles for every year (takes no arguments).
test:all:clj   Run clj tests for every year (takes no arguments).
watch:cljn     Watch files and re-run the affected cljn tests.
run:cljn       Run cljn puzzles: [day] [year]. No args runs every day of the current year.
test:cljn      Run cljn tests: [day] [year]. No args runs every day of the current year.
run:all:cljn   Run cljn puzzles for every year (takes no arguments).
test:all:cljn  Run cljn tests for every year (takes no arguments).
watch:all      Watch files and re-run the affected tests in every dialect.
run:all        Run puzzles for every year in every dialect (takes no arguments).
test:all       Run tests for every year in every dialect (takes no arguments).
test:affected  Run tests affected by git changes in every dialect: [base-ref]. Default: uncommitted changes.
fmt            Format .clj/.cljc/.edn files in place. Optional paths limit the scope.
fmt:check      Check formatting without changing files (non-zero exit if unformatted).
lint           Lint .clj/.cljc/.edn files with clj-kondo. Optional paths limit the scope.
check          Run the formatting check and the linter; fails if either does.
gen:day        Generate src/res/test files for a day: <day> [year]. Year defaults to the current AoC year.
gen:year       Create the src/res/test directories for a year: [year]. Defaults to the current AoC year.
hooks:install  Enable the versioned git hooks in .githooks.
```

### Quick links

1. [The Advent of Code site](https://adventofcode.com).
2. [Babashka installation](https://github.com/babashka/babashka#installation).
