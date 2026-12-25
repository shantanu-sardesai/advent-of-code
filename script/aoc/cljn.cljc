(ns aoc.cljn
  (:require [babashka.process :refer [shell]]
            [clojure.string :as str]))

(def module-path
  (delay (-> (shell {:out :string} "clojure" "-Spath") :out str/trim)))

(defn main-run [file-ns & args]
  (apply shell "jank" "--eager" "--no-debug"
         "--module-path" @module-path
         "run-main" file-ns
         (when (seq args) (cons "--" args))))

(defn nrepl
  [& args]
  (apply main-run 'aoc.nrepl args))
