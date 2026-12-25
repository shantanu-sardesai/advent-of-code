(ns year-2026-test.day-02-test
  (:require [clojure.test :as t :refer [deftest testing is]]
            [year-2026.day-02 :as d2]))

(deftest test-day-02-part-1
  (testing "walk"
    (let [wlk (comp d2/answer-1 d2/parse-data)]
      (is (= 16 (wlk "obbvb")))
      (is (= 11 (wlk "roygbv")))
      (is (= 30 (wlk "vbgyor")))
      (is (= 35 (wlk "vvvvvv"))))))

(deftest test-day-02-part-2
  (testing "long walk"
    (let [max-wlk (comp d2/answer-2 d2/parse-data)]
      (is (= 32 (max-wlk "rybryb")))
      (is (= 33 (max-wlk "vrvbvg")))
      (is (= 55 (max-wlk "groovyyoyo")))
      (is (= 103 (max-wlk "roygbvroygbvroygbv"))))))
