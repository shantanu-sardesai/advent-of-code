(ns aoc.cli
  (:require [aoc.common :as c]
            [aoc.dialects :refer [dialects]]
            [aoc.runner :as rnr]
            [aoc.ui :as ui]))

(def ^:private runners
  {:run  rnr/run-puzzles
   :test rnr/run-tests})

(defn- die!
  "Prints `msg` to stderr and exits with status 1."
  [msg]
  (binding [*out* *err*]
    (println (ui/fail msg)))
  (System/exit 1))

(defn- label
  [dialect-id cmd {:keys [year day]}]
  (str (name dialect-id) " " (name cmd) " " year (when day (str " day " day))))

(defn- attempt
  "Runs `thunk`. Returns nil on success, or the failing process's exit code if a
  `shell` call inside it exited non-zero. Any other exception propagates."
  [thunk]
  (try
    (thunk)
    nil
    (catch clojure.lang.ExceptionInfo e
      (or (:exit (ex-data e))
          (throw e)))))

(defn exec
  "Entry point for every run or test task.

  cmd:         :run | :test
  dialect-ids: seq of keys of `aoc.dialects/dialects`
  scope:       :selected (day/year args, year defaults to current) | :all (every year)
  cli-args:    *command-line-args*

  Runs every dialect/target combination even if some fail, then exits non-zero
  if any of them failed."
  [cmd dialect-ids scope cli-args]
  (when (and (= scope :all) (seq cli-args))
    (die! (str "The :all commands take no arguments, got: " (pr-str cli-args))))
  (let [runner  (runners cmd)
        targets (c/targets scope (c/read-in cli-args))
        failures
        (doall
         (for [id     dialect-ids
               :let   [dialect-fn (get-in dialects [id cmd])]
               :when  (or dialect-fn
                          (die! (str "No " (name cmd) " function registered for "
                                     (name id))))
               t      targets
               :let   [_    (println (ui/heading (str "== " (label id cmd t))))
                       exit (attempt #(runner dialect-fn t))]
               :when  exit]
           [(label id cmd t) exit]))]
    (when (seq failures)
      (binding [*out* *err*]
        (println (ui/fail "\nFailed:"))
        (doseq [[l exit] failures]
          (println " " l (ui/fail (str "(exit " exit ")")))))
      (System/exit 1))))
