(ns runner
  (:require [clojure.test :as t]))

(defn -main [& args]
  (let [nses (map symbol args)]
    (apply require nses)
    (let [{:keys [fail error]} (apply t/run-tests nses)]
      (when-not (zero? (+ fail error))
        (shutdown-agents)
        (println "Tests failed!")))))
