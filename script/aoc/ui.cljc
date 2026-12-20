(ns aoc.ui)

(def ^:private codes
  {:bold 1, :dim 2, :red 31, :green 32, :yellow 33, :blue 34, :cyan 36})

(defn- color? []
  (and (nil? (System/getenv "NO_COLOR"))
       (some? (System/console))))

(defn paint [style s]
  (if (color?)
    (str "\u001b[" (codes style) "m" s "\u001b[0m")
    s))

(defn heading [s] (paint :bold (paint :cyan s)))
(defn ok      [s] (paint :green s))
(defn fail    [s] (paint :red s))
