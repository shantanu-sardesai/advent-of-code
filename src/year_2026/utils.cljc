(ns year-2026.utils)

(defn frequent
  "Returns the n most frequent items from provided collection."
  [n col]
  (->>
    col
    frequencies
    (sort-by val >)
    (take n)
    keys))
