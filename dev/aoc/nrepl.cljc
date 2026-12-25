(ns aoc.nrepl)

(defn -main
  "Starts the nREPL server for the dialect running this file."
  [& args]
  #?(:clj
       ;; requiring-resolve keeps clj-kondo and the other dialects from needing
       ;; nREPL on their classpath.
       (apply (requiring-resolve 'nrepl.cmdline/-main)
              "--middleware" "[cider.nrepl/cider-middleware]"
              (when-let [p (first args)] ["--port" p]))
       :jank
       (do (require '[jank.nrepl.server.core :as nrepl])
           ; BUG: The `eval` use is required due to
           ;  https://github.com/clojurenative/clojurenative/issues/1284.
           ((eval 'nrepl/-main)
            ; FIXME: The cljn nREPL server currently doesn't support setting
            ;  the port outside the terminal client.
            (when-let [p (first args)] ["--port" p])))
       :default
       (throw (ex-info "nREPL isn't wired up for this dialect yet" {}))))
