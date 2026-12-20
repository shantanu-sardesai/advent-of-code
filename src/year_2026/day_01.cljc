(ns year-2026.day-01
  (:require [clojure.string :as str]))

(defn frequent
  "Returns the n most frequent items from provided collection."
  [n col]
  (->> col
       frequencies
       (sort-by val >)
       (take n)
       keys))

(defn common-ids
  "Since according to the elves there are a lot of contraptions,
  gizmos, and apparatuses it is assumed that the 3 most common
  ids would be them.
  
  Takes a collection of ids and returns the 3 most frequent
  elements."
  [col]
  (frequent 3 col))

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
