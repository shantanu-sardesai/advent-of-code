(ns aoc.common
  (:require [babashka.fs :as fs]
            [clojure.string :as str]))

(ns aoc.common
  (:require [babashka.fs :as fs]
            [clojure.string :as str]))

(def current-year
  "The latest Advent of Code year that I'm working on or have completed."
  2026)

(defn ns->path [file-ns]
  (-> file-ns (str/replace "-" "_") (str/replace "." "/")))

(defn path->ns [path]
  (-> (str path) (str/replace "_" "-") (str/replace "/" ".")))

(defn available-years [root]
  (->> (fs/list-dir root)
       (filter fs/directory?)
       (keep #(some->> (fs/file-name %) (re-matches #"year_(\d+)") second parse-long))
       sort))

(defn available-days [root year]
  (let [dir (fs/path root (str "year_" year))]
    (when (fs/directory? dir)
      (->> (fs/list-dir dir)
           (filter fs/regular-file?)
           (keep #(some->> (fs/file-name %) (re-matches #"day_(\d+)\.cljc") second parse-long))
           sort))))

(defn test-namespaces [year-str]
  (let [root "test"
        dir  (fs/path root (ns->path year-str))]
    (->> (fs/glob dir "*_test.cljc" {:max-depth 1})
         (map #(path->ns (fs/strip-ext (fs/relativize root %))))
         sort)))

(defn read-in
  "Parses `[day year & args]` from the command line into a map."
  [cli-args]
  (let [[d yr & args] cli-args]
    {:day  (some-> d parse-long)
     :year (or (some-> yr parse-long) current-year)
     :args args}))

(defn targets
  "Resolves a selection into [{:year y :day d-or-nil} ...]."
  [scope {:keys [day year]}]
  (case scope
    :selected [{:year year :day day}]
    :all      (map (fn [y] {:year y}) (available-years "src"))))
