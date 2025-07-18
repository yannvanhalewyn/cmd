(ns cmd.jj
  (:require
    [clojure.string :as str]
    [cmd.utils :as u]))

;; jj help -k templates | glow -p

(defn get-changes []
  (->>
    (u/run-cmd
      ["jj" "log" "-r" "trunk()::@"
       "--no-graph"
       "-T" "change_id.shortest(8) ++ \" \" ++ description ++ \" \" ++ bookmarks"])
    (str/split-lines)
    (into []
      (comp
        (map str/trim)
        (remove #(= % "zzzzzzzz"))))))

(comment
  (clojure.pprint/pprint
   (get-changes)))
