(ns year-2026.day-02
  (:require [clojure.string :as str]
            [util.logger :as log]))

;; Quick link: https://adventofcode.com/2026/day/2.

(def weights {:r 1
              :o 2
              :y 3
              :g 4
              :b 5
              :v 6})

(defn distance
  [x y]
  (if (< x y)
    (- y x)
    (- (count weights) (- y x))))

(defn walk
  "How far the robot's current program will take it.
  
  The waypoints appear in a repeating pattern of six colors: red (r),
  orange (o), yellow (y), green (g), blue (b), and violet (v). The robot
  starts at a red waypoint. The robot always goes to the very next
  waypoint of the indicated color."
  [program]
  (->> program
       (map weights)
       (map distance)
       (reduce + 0)))

(defn parse-data
  [data]
  (as-> data $
    (str/trim $)
    (str/split $ #"")
    (map keyword $)))

(comment
  (let [data-str "roygbvroygbvroygbvroygbvroygbvroygbvroygbvroygbv"
        program (parse-data data-str)
        answer (walk program)]
    answer))

(defn -main
  "Solves the day 02 puzzle for `data` (the puzzle input as a string)."
  [data]
  (let [program (parse-data data)
        answer (walk program)]
    (log/info "Answer:" answer)
    answer))
