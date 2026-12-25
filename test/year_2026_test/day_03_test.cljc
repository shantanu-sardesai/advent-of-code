(ns year-2026-test.day-03-test
  (:require [clojure.test :as t :refer [deftest are testing]]
            [year-2026.day-03 :as d3]))

;; Replace ::todo with the expected answer.
(deftest test-day-03
  (testing "square counts"
    (are [map cnt] (= cnt (d3/-main map))
      "#...#
.....
.....
.....
#...#" 1

      ".#..#
.....
.....
.#..#
....." 1

      ".....
.....
.##..
.##..
....." 1

      "#.###
.##.#
##.##
.#.#.
.##.#" 1

      "#..#
.##.
.##.
#..#" 2

      "#...#
.....
..#.#
.....
#.#.#" 2

      "#...#..
.......
..#...#
.......
#...#..
.......
..#...#" 2

      ".##..
.##.#
.....
#.##.
..##." 2

      "#.#.#
.....
#.#.#
.....
#.#.#" 5

      "#####
#####
#####
#####
#####" 30)))
