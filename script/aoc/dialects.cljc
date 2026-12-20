(ns aoc.dialects
  (:require [aoc.cljn :as cljn]))

(def dialects
  "Holds the registered dialects."
  {:cljn {:run  cljn/main-run
          :test cljn/main-run}})
