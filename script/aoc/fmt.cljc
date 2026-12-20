(ns aoc.fmt
  (:require [aoc.ui :as ui]
            [babashka.fs :as fs]
            [babashka.process :refer [shell]]))

(def ^:private targets
  "Files and directories to format. Missing ones are skipped."
  ["src" "test" "script" "bb.edn" "deps.edn"])

(defn- run-cljfmt
  "Runs cljfmt `cmd` (\"fix\" or \"check\") over the existing targets.
  Exits the process non-zero if cljfmt does."
  [cmd paths]
  (let [paths (if (seq paths) paths (filter fs/exists? targets))]
    (println (ui/heading (str "== cljfmt " cmd)))
    (try
      (apply shell "clojure" "-M:fmt" cmd paths)
      (println (ui/ok (if (= cmd "check") "Formatting OK" "Formatted")))
      (catch clojure.lang.ExceptionInfo e
        (if-let [exit (:exit (ex-data e))]
          (do (println (ui/fail (if (= cmd "check")
                                  "Formatting issues found (run `bb fmt` to fix)"
                                  "cljfmt failed")))
              (System/exit exit))
          (throw e))))))

(defn fix   [paths] (run-cljfmt "fix" paths))
(defn check [paths] (run-cljfmt "check" paths))
