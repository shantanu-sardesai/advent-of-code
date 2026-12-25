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

(def inv-weights
  (->> weights
       (map #(let [[k v] %] [v k]))
       (into {})))

(defn distance
  [x y]
  (if (< x y)
    (- y x)
    (+ (count weights) (- y x))))

(defn walk
  "How far the robot's current program will take it.
  
  The waypoints appear in a repeating pattern of six colors: red (r),
  orange (o), yellow (y), green (g), blue (b), and violet (v). The robot
  starts at a red waypoint. The robot always goes to the very next
  waypoint of the indicated color."
  [data]
  (let [program (map keyword data)
        waypoints (cons :r program) ; Since the bot always starts at red (r) we add it to the waypoints.
        vertices (map weights waypoints)
        edges (map vector vertices (drop 1 vertices))
        distances (map #(apply distance %) edges)]
    (apply + distances)))

(defn parse-data
  [data]
  (-> data
      str/trim
      (str/split #"")))

(defn answer-1
  [program]
  (let [answer (walk program)]
    (log/info "Answer:" answer)
    answer))

(def relative-maximum
  (let [cnt (count weights)
        cyc (cycle (map inv-weights (range 1 (inc cnt))))] ; TODO: Would be good if I can just switch to waypoint keywords here.
    (->> weights
         (map #(let [[k w] %]
                 [k (reverse (take cnt (drop w cyc)))]))
         (into {}))))

(defn find-maximum
  [from waypoint-count]
  (let [farthest (relative-maximum from)]
    (some #(when (pos? (waypoint-count % 0)) %) farthest)))

(defn maximise
  [data]
  (let [program (map keyword data)
        consumed (comp zero? #(apply + %) vals)]
    (loop [waypoint-count (frequencies program)
           maximised [:r]] ; Since the bot always starts at red (r) we add it first.
      (if (consumed waypoint-count)
        maximised
        (let [prev (last maximised)
              cur (find-maximum prev waypoint-count)
              cnt (if (contains? waypoint-count cur)
                    (dec (waypoint-count cur))
                    0)]
          (recur (assoc waypoint-count cur cnt)
                 (conj maximised cur)))))))

(comment
  (sorted-map :a 5 :b 2)
  (sorted-map-by (fn [k v] k) :a 5 :b 2)

  (println weights)
  (println relative-maximum)

  ((comp zero? #(apply + %) vals) {:k 1 :v 2 :z -3})

  (let [cnt (count weights)
        cyc (cycle (map inv-weights (range 1 (inc cnt))))]
    (take cnt (drop cnt cyc)))

  (let [wlk (comp maximise parse-data)]
    (wlk "vrvbvg"))

  (let [f (relative-maximum :r)
        waypoint-count {:r 2, :y 2, :b 2}]
    (map #(pos? (waypoint-count % 0)) f))

  (require '[clojure.repl :as r])
  (r/doc conj)
  (r/doc vec))

(defn answer-2
  [program]
  (let [maximised-path (maximise program)
        maximised-path' (drop 1 maximised-path) ; We need to drop the first `:r` since `walk` will add it back.
        distance (walk (map name maximised-path'))]
    (log/info "The maximised path:" maximised-path)
    (log/info "Answer:" distance)
    distance))

(defn -main
  "Solves the day 02 puzzle for `data` (the puzzle input as a string)."
  [data]
  (let [program (parse-data data)]
    (answer-1 program)
    (answer-2 program)))
