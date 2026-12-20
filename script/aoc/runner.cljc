(ns aoc.runner
  (:require [aoc.common :as c]
            [aoc.ui :as ui]))

(defn- day-ns [year day]
  (str "year-" year ".day-" (format "%02d" day)))

(defn run-puzzles
  "Calls `f` with the day namespace and data string for each selected day."
  [f {:keys [year day]}]
  (doseq [d (if day [day] (c/available-days "src" year))]
    (println)
    (when-not day
      (println (ui/heading (str "=== day " d)))
      (println))
    (let [file-ns (day-ns year d)
          data    (slurp (str "res/" (c/ns->path file-ns) ".txt"))]
      (f file-ns data))
    (println)))

(defn run-tests
  "Calls `f` once with the test runner main name string and the test namespaces
  for the target."
  [f {:keys [year day]}]
  (let [year-str (str "year-" year "-test")
        nses     (if day
                   [(str year-str ".day-" (format "%02d" day) "-test")]
                   (seq (c/test-namespaces year-str)))]
    (if nses
      (apply f "runner" nses)
      (println "No tests found for" year))))
