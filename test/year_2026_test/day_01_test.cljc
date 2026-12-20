(ns year-2026-test.day-01-test
  (:require [clojure.test :refer [deftest testing is]]
            [year-2026.day-01 :as d1]))

(deftest test-day-01-part-1
  (let [data-str "
57
57
55
57
76
78
57
45
43
78
43
76
43
78
57
45
57
76
43
43
76
"
        data (d1/parse-data data-str)]
    (testing "frequent ids"
      (let [res (d1/common-ids data)]
        (is (= res '(57 43 76)))
        (testing "only 3 are returned"
          (is (= 3 (count res))))))

    (testing "answer"
      (is (= 186276 (d1/answer-1 data))))))

(deftest test-day-02-part-2
  (let [data-str "
57
57
55
57
76
78
57
45
43
78
43
76
43
78
57
45
57
76
43
43
76
"
        data (d1/parse-data data-str)]
    (testing "infrequent ids"
      (let [res (d1/uncommon-ids data)]
        (is (= res '(55 45 78)))
        (testing "only 3 are returned"
          (is (= 3 (count res))))))

    (testing "answer"
      (is (= 193050 (d1/answer-2 data))))))
