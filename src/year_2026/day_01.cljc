(ns year-2026.day-01
  (:require [clojure.string :as str]
            [util.logger :as log]))

;; Quick link: https://adventofcode.com/2026/day/1.

(defn frequent
  "Returns the n most frequent items from provided collection."
  ([n col] (frequent n > col))
  ([n cmp col]
   (->> col
        frequencies
        (sort-by val cmp)
        (take n)
        keys)))

(defn common-ids
  "Since according to the elves there are a lot of contraptions,
  gizmos, and apparatuses it is assumed that the 3 most common
  ids would be them.
  
  Takes a collection of ids and returns the 3 most frequent
  elements."
  [col]
  (frequent 3 col))

(defn uncommon-ids
  "Since one of the Elves vaguely recalls her grandfather complaining
  about how he had to walk all the way across the shed every time he
  needed a thingamajig, thingamabob, or a screw, since there were
  always so few containers of each.
  
  Takes a collection of ids and returns the 3 most infrequent
  elements."
  [col]
  (frequent 3 < col))

(defn parse-data
  [data]
  (->> data
       str/trim
       str/split-lines
       (map parse-long)))

(defn answer-1
  [ids]
  (let [common-ids (common-ids ids)
        answer (apply * common-ids)]
    (log/info "The three common IDs:" common-ids)
    (log/info "Answer part 1:" answer)
    answer))

(defn answer-2
  [ids]
  (let [infrequent-ids (uncommon-ids ids)
        answer (apply * infrequent-ids)]
    (log/info "The three common IDs:" infrequent-ids)
    (log/info "Answer part 2:" answer)
    answer))

(defn -main
  "Solves the day 01 puzzle for `data` (the puzzle input as a string)."
  [data]
  (let [ids (parse-data data)]
    (answer-1 ids)
    (answer-2 ids)))
