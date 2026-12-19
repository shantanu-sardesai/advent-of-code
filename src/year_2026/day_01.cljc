(ns year-2026.day-01
  (:require [clojure.string :as str]
            [year-2026.utils :as u]))

(defn common-ids
  "Since according to the elves there are a lot of contraptions,
  gizmos, and apparatuses it is assumed that the 3 most common
  ids would be them.
  
  Takes a collection of ids and returns the 3 most frequent
  elements."
  [col]
  (u/frequent 3 col))

(defn parse-data
  [data]
  (->> data
       str/trim
       str/split-lines
       (map parse-long)))

(defn -main
  [data]
  (let [ids (parse-data data)
        common-ids (common-ids ids)
        answer (apply * common-ids)]
    (println "The three common IDs:" common-ids)
    (println "Answer:" answer)
    answer))
