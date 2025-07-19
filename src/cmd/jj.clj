(ns cmd.jj
  (:require
    [clojure.string :as str]
    [cmd.utils :as u]))

(defn- parse-change-line [line]
  (let [[change-id description bookmarks] (str/split line #",")]
    {:change-id change-id
     :description description
     :bookmarks bookmarks}))

;; jj help -k templates | glow -p

(def ^:private log-template
  (str
   (str/join " ++ \",\" ++ "
     ["change_id.shortest(8)"
      "description.first_line()"
      "local_bookmarks"])
   " ++ \"\n\""))

(defn get-changes []
  (->>
    (u/run-cmd
      ["jj" "log" "-r" "trunk()::@" "-T" log-template])
    (str/split-lines)
    (into []
      (comp
        (map str/trim)
        (map parse-change-line)
        (remove #(= (:change-id %) "zzzzzzzz"))))))

(defn get-commit-sha [change-id]
  (u/run-cmd
    ["jj" "log" "-r" change-id  "--no-graph" "-T" "commit_id"]))

(comment
  (clojure.pprint/pprint
   (get-changes))
  (get-commit-sha "zo"))
