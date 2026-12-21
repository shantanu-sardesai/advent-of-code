(ns year-2026-test.day-02-test
  (:require [clojure.test :as t :refer [deftest testing is]]
            [year-2026.day-02 :as d2]))

(deftest test-day-02
  (testing "walk"
    (let [wlk (comp d2/walk d2/parse-data)]
      (is (= 16 (wlk "obbvb")))
      (is (= 11 (wlk "roygbv")))
      (is (= 30 (wlk "vbgyor")))
      (is (= 35 (wlk "vvvvvv"))))))
