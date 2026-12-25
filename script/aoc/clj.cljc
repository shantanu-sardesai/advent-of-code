(ns aoc.clj
  (:require [babashka.process :refer [shell]]))

(defn main-run [file-ns & args]
  (apply shell "clojure"
         "-M"
         "-m" file-ns
         (when (seq args) args)))

(defn nrepl
  [& args]
  (apply shell "clojure" "-M:nrepl" "-m" "aoc.nrepl" args))
