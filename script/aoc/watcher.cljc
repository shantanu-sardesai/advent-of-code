(ns aoc.watcher
  (:require [aoc.common :as c]
            [aoc.dialects :refer [dialects]]
            [aoc.runner :as rnr]
            [aoc.ui :as ui]
            [babashka.fs :as fs]
            [clojure.java.io :as io]
            [clojure.string :as str]))

(def ^:private roots ["src" "test" "res"])
(def ^:private watched-exts #{"clj" "cljc" "jank" "txt"})

(defn- snapshot
  "Map of path string -> last-modified millis for every watched file."
  []
  (into {}
        (comp (mapcat #(file-seq (io/file %)))
              (filter #(.isFile ^java.io.File %))
              (filter #(watched-exts (fs/extension %)))
              (map (fn [^java.io.File f] [(str f) (.lastModified f)])))
        roots))

(defn- changed-paths
  "Paths that were added, removed or modified between two snapshots."
  [before after]
  (->> (set (concat (keys before) (keys after)))
       (remove #(= (before %) (after %)))
       sort))

(defn- path->target
  "Maps a changed file to {:year y :day d} or, when unsure, {:year y}."
  [path]
  (let [parts (str/split path #"/")
        [_ dir file] parts
        year  (some->> dir (re-matches #"year_(\d+)(?:_test)?") second parse-long)
        day   (some->> file
                       (re-matches #"day_(\d+)(?:_test)?\.(?:cljc|clj|jank|txt)")
                       second
                       parse-long)]
    (cond
      (and year day (= 3 (count parts))) {:year year :day day}
      year                               {:year year}
      :else                              {:year c/current-year})))

(defn- test-exists? [year day]
  (let [year-str (str "year-" year "-test")
        day-ns   (str year-str ".day-" (format "%02d" day) "-test")]
    (some #{day-ns} (c/test-namespaces year-str))))

(defn resolve-targets
  "Turns changed paths into a minimal, ordered list of targets."
  [paths]
  (let [targets     (->> paths
                         (map path->target)
                         (map (fn [{:keys [year day] :as t}]
                                (if (and day (not (test-exists? year day)))
                                  {:year year}
                                  t)))
                         set)
        whole-years (set (keep (fn [{:keys [year day]}] (when-not day year))
                               targets))]
    (->> targets
         (remove (fn [{:keys [year day]}] (and day (whole-years year))))
         (sort-by (juxt :year #(or (:day %) 0))))))

(defn- target-label [dialect-id {:keys [year day]}]
  (str (name dialect-id) " test " year
       (if day (str " day " day) " (all days)")))

(defn- elapsed-str [start-nanos]
  (format "%.1fs" (/ (- (System/nanoTime) start-nanos) 1e9)))

(defn- run-target!
  "Runs one target for one dialect. Returns true on success. A failing test
  must not kill the watcher, so every failure is caught and reported."
  [dialect-id target]
  (let [f     (get-in dialects [dialect-id :test])
        label (target-label dialect-id target)
        start (System/nanoTime)]
    (println (ui/heading (str "== " label)))
    (try
      (rnr/run-tests f target)
      (println (ui/ok (str "PASSED " label)) (ui/dim (str "(" (elapsed-str start) ")")))
      true
      (catch clojure.lang.ExceptionInfo e
        (if-let [exit (:exit (ex-data e))]
          (println (ui/fail (str "FAILED " label " (exit " exit ")"))
                   (ui/dim (str "(" (elapsed-str start) ")")))
          (println (ui/fail (str "ERROR " label ": " (ex-message e)))))
        false)
      (catch Exception e
        (println (ui/fail (str "ERROR " label ": " (ex-message e))))
        false))))

(defn- print-changes [paths]
  (println (ui/dim (str "Changed: " (str/join ", " (take 5 paths))
                        (when (> (count paths) 5)
                          (str " (+" (- (count paths) 5) " more)"))))))

(defn watch
  "Watches src/test/res and re-runs the affected tests for each dialect in
  `dialect-ids` whenever files change. Blocks until interrupted (Ctrl-C)."
  [dialect-ids]
  (println (ui/heading "Watching")
           (ui/dim (str (str/join ", " roots) " for "
                        (str/join ", " (map name dialect-ids))
                        " - Ctrl-C to stop.")))
  (loop [state (snapshot)]
    (Thread/sleep 300)
    (let [now (snapshot)]
      (if (= state now)
        (recur state)
        (do
          ;; Debounce: let editors finish writing (save + format, etc.)
          (Thread/sleep 200)
          (let [settled (snapshot)
                paths   (changed-paths state settled)
                targets (resolve-targets paths)]
            (ui/clear-screen)
            (print-changes paths)
            (let [results (doall (for [t targets, id dialect-ids]
                                   (run-target! id t)))]
              (println)
              (if (every? true? results)
                (println (ui/ok "All passed") (ui/dim "- waiting for changes"))
                (println (ui/warn (str (count (remove true? results)) " failed"))
                         (ui/dim "- waiting for changes"))))
            ;; `settled` is the baseline, so edits made while tests were
            ;; running are picked up on the next iteration.
            (recur settled)))))))
