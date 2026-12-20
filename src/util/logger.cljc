(ns util.logger)

(def ^:dynamic *enabled*
  "When false, nothing is logged. Rebind with `binding`."
  true)

(def ^:dynamic *min-level*
  "Minimum level to log: :debug, :info, :warn or :error."
  :info)

(def ^:dynamic *color*
  "When true, the level tag is wrapped in ANSI colors. Defaults to false in
  browsers (whose console does not render ANSI codes)."
  #?(:cljs (not (exists? js/window))
     :default true))

(def ^:private level->rank
  {:debug 0, :info 1, :warn 2, :error 3})

(def ^:private level->ansi
  {:debug "36"   ; cyan
   :info  "32"   ; green
   :warn  "33"   ; yellow
   :error "31"}) ; red

(defn- paint [level s]
  (if *color*
    (let [esc (str (char 27) "[")]
      (str esc (get level->ansi level "0") "m" s esc "0m"))
    s))

(defn- enabled? [level]
  (and *enabled*
       (>= (get level->rank level 3)
           (get level->rank *min-level* 1))))

(defn- log
  "Prints `args` prefixed with the colored level if logging is enabled for `level`."
  [level & args]
  (when (enabled? level)
    (apply println (paint level (str "[" (name level) "]")) args)))

(defn debug [& args] (apply log :debug args))
(defn info  [& args] (apply log :info  args))
(defn warn  [& args] (apply log :warn  args))
(defn error [& args] (apply log :error args))
