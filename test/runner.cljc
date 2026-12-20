(ns runner
  (:require [clojure.test :as t]
            [util.logger :as log]))

(defn- fail!
  "Terminates with a non-zero status so callers (bb tasks, CI, the pre-commit
  hook) can tell the tests failed."
  []
  (log/error "Tests failed!")
  #?(:clj     (do (shutdown-agents) ;; cljn hasn't yet ported this var.
                  (System/exit 1))
     :default (throw (ex-info "Tests failed!" {}))))

(defn- run-ns
  "Runs the tests of one namespace and prints a PASSED/FAILED line for it.
  Returns the number of failures plus errors."
  [ns-sym]
  (let [{:keys [fail error]} (binding [log/*enabled* false]
                               (t/run-tests ns-sym))
        bad (+ fail error)]
    (println)
    (if (zero? bad)
      (log/info (str "PASSED " ns-sym))
      (log/error (str "FAILED " ns-sym " (" bad " failing)")))
    bad))

(defn -main [& args]
  (let [nses (map symbol args)]
    (apply require nses)
    (let [bad (reduce + (doall (map run-ns nses)))]
      (when-not (zero? bad)
        (fail!)))))
