(ns aoc.gen
  (:require [aoc.common :as c]
            [aoc.ui :as ui]
            [babashka.fs :as fs]
            [clojure.string :as str]))

(defn- die! [msg]
  (binding [*out* *err*]
    (println (ui/fail msg)))
  (System/exit 1))

(defn- render
  "Replaces each {{key}} in `template` with its value (literal replacement)."
  [template vals]
  (reduce-kv (fn [s k v] (str/replace s (str "{{" (name k) "}}") (str v)))
             template
             vals))

(def ^:private src-template
  "(ns year-{{year}}.day-{{day}})

;; Quick link: https://adventofcode.com/{{year}}/day/{{day-num}}.

(defn -main
  \"Solves the day {{day}} puzzle for `data` (the puzzle input as a string).\"
  [data]
  (let [answer (count data)]
    (println \"Answer:\" answer)
    answer))
")

(def ^:private test-template
  "(ns year-{{year}}-test.day-{{day}}-test
  (:require [clojure.test :as t :refer [deftest is]]
            [year-{{year}}.day-{{day}} :as d{{day-num}}]))

;; Replace ::todo with the expected answer.
(deftest test-day-{{day}}
  (let [data-str \" \"]
    (is (= ::todo (d{{day-num}}/-main data-str)))))
")

(defn- write-file!
  "Creates `path` (and parent dirs) with `content` unless it already exists.
  Never overwrites. Returns :created or :skipped."
  [path content]
  (if (fs/exists? path)
    (do (println (ui/warn "  skipped") (ui/dim (str path " (exists)")))
        :skipped)
    (do (fs/create-dirs (fs/parent path))
        (spit (str path) content)
        (println (ui/ok "  created") (str path))
        :created)))

(defn- make-dir!
  "Creates `dir` with a .gitkeep (git doesn't track empty directories)."
  [dir]
  (let [keep-file (fs/path dir ".gitkeep")]
    (if (fs/exists? dir)
      (println (ui/warn "  skipped") (ui/dim (str dir " (exists)")))
      (do (fs/create-dirs dir)
          (spit (str keep-file) "")
          (println (ui/ok "  created") (str dir "/"))))))

(defn gen-day
  "Generates the src, res and test files for `day` of `year`. Existing files
  are left untouched."
  [cli-args]
  (let [{:keys [day year]} (c/read-in cli-args)]
    (when-not day
      (die! "Usage: bb gen:day <day> [year]"))
    (when-not (<= 1 day 25)
      (die! (str "Day must be between 1 and 25, got: " day)))
    (let [dd   (format "%02d" day)
          vals {:year year :day dd :day-num day}]
      (println (ui/heading (str "== gen:day " year " day " dd)))
      (write-file! (fs/path "src" (str "year_" year) (str "day_" dd ".cljc"))
                   (render src-template vals))
      (write-file! (fs/path "res" (str "year_" year) (str "day_" dd ".txt"))
                   "")
      (write-file! (fs/path "test" (str "year_" year "_test")
                            (str "day_" dd "_test.cljc"))
                   (render test-template vals)))))

(defn gen-year
  "Creates the src, res and test directories for `year` (default: current)."
  [cli-args]
  (let [[y] cli-args
        year (if y (parse-long y) c/current-year)]
    (when-not year
      (die! (str "Year must be a number, got: " y)))
    (println (ui/heading (str "== gen:year " year)))
    (doseq [dir [(fs/path "src" (str "year_" year))
                 (fs/path "res" (str "year_" year))
                 (fs/path "test" (str "year_" year "_test"))]]
      (make-dir! dir))))
