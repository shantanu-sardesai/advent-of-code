(ns aoc.dialects
  (:require [aoc.clj :as clj]
            [aoc.cljn :as cljn]))

(def dialects
  "Holds the registered dialects."
  {:clj {:run clj/main-run
         :test clj/main-run
         :nrepl clj/nrepl}
   :cljn {:run  cljn/main-run
          :test cljn/main-run
          :nrepl cljn/nrepl}})
