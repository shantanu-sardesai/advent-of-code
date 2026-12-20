(ns aoc.affected
  (:require [aoc.cli :as cli]
            [aoc.common :as c]
            [aoc.dialects :refer [dialects]]
            [aoc.ui :as ui]
            [babashka.fs :as fs]
            [babashka.process :refer [shell]]
            [clojure.string :as str]))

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

(def ^:private roots #{"src" "test" "res"})
(def ^:private exts #{"clj" "cljc" "jank" "txt"})

(defn- relevant? [path]
  (and (roots (first (str/split path #"/")))
       (exts (fs/extension path))))

(defn- git-lines [& args]
  (->> (:out (apply shell {:out :string} "git" args))
       str/split-lines
       (remove str/blank?)))

(defn changed-files
  "Files changed relative to `base` (a ref such as origin/main), or, when
  `base` is nil, staged + unstaged changes against HEAD plus untracked files."
  [base]
  (->> (if base
         (git-lines "diff" "--name-only" (str base "...HEAD"))
         (concat (git-lines "diff" "--name-only" "HEAD")
                 (git-lines "ls-files" "--others" "--exclude-standard")))
       distinct
       sort))

(defn run
  "Runs the tests affected by the current changes in every dialect."
  [base]
  (let [files   (filter relevant? (changed-files base))
        targets (resolve-targets files)]
    (if (empty? targets)
      (println (ui/ok "No affected tests") (ui/dim "- nothing under src/test/res changed"))
      (do
        (println (ui/dim (str "Changed: " (str/join ", " (take 5 files))
                              (when (> (count files) 5)
                                (str " (+" (- (count files) 5) " more)")))))
        (cli/exec-targets :test (keys dialects) targets)))))
