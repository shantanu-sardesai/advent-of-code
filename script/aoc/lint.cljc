(ns aoc.lint
  (:require [aoc.ui :as ui]
            [babashka.fs :as fs]
            [babashka.process :refer [shell]]))

(def ^:private targets
  "Directories to lint. Missing ones are skipped."
  ["src" "test" "script"])

(defn- kondo-cmd
  "Native binary when available (instant start), else the JVM alias."
  []
  (if (fs/which "clj-kondo")
    ["clj-kondo"]
    ["clojure" "-M:lint"]))

(defn lint
  "Lints `paths`, or all `targets` when none are given. Exits non-zero if
  clj-kondo reports errors (or warnings, since `--fail-level` is `warning`)."
  [paths]
  (let [paths (if (seq paths) paths (filter fs/exists? targets))]
    (println (ui/heading "== clj-kondo"))
    (try
      (apply shell (concat (kondo-cmd)
                           ["--fail-level" "warning" "--parallel" "--lint"]
                           paths))
      (println (ui/ok "No lint issues"))
      (catch clojure.lang.ExceptionInfo e
        (if-let [exit (:exit (ex-data e))]
          (do (println (ui/fail "Lint issues found"))
              (System/exit exit))
          (throw e))))))
