(ns cmd.jj
  (:require
    [clojure.string :as str]
    [cmd.utils :as u]))

(def current-change-icon "◉")
(def graph-node-icon "○")
(def trunk-node-icon "◆")

(def ^:private split-log-line-regex
  #"^(.*)([k-z]{8})---(.*)---(.*)")

(defn- parse-change-line
  "Parses a line change as would be returned by the log template.

  Example:

      \"│ ○  lmwkmurr---Update db examples---some-bookmark\"

  Returns:

      {:graph-section \"│ ○\"
       :status-icon \"○\"
       :change-id \"lmwkmurr\"
       :description \"Update db examples\"
       :bookmarks \"some-bookmark\"}
  "
  [line]
  (let [[_ graph-section change-id description bookmarks]
        (re-find split-log-line-regex line)
        status-icon (re-find (re-pattern (format "[%s%s%s]"
                                           current-change-icon
                                           graph-node-icon
                                           trunk-node-icon))
                      line)]
    {;; :_original-line line
     :graph-section graph-section
     :status-icon status-icon
     :change-id change-id
     :description (not-empty description)
     :bookmarks (not-empty bookmarks)}))

(comment
  (def example-log-line "│ ○  lmwkmurr---Update db examples---")
  (re-find split-log-line-regex example-log-line)
  (re-find #"[◉○)]" example-log-line))

;; jj help -k templates | glow -p

(def ^:private log-template
  (str
    (str/join " ++ \"---\" ++ "
      ["change_id.shortest(8)"
       "description.first_line()"
       "local_bookmarks"])
    " ++ \"\n\""))

(defn get-changes []
  (->>
    (u/run-cmd
      ["jj" "log"
       ;;"-r" "trunk()::@"
       "-T" log-template])
    (str/split-lines)
    (into []
      (comp
        (map str/trim)
        (map parse-change-line)
        (remove #(= (:change-id %) "zzzzzzzz"))
        ;; Since we kept the graph for status node, we get some junk lines
        ;; about the graph.
        (filter :change-id)))))

(defn get-commit-sha [change-id]
  (u/run-cmd
    ["jj" "log" "-r" change-id  "--no-graph" "-T" "commit_id"]))

(defn get-bookmarks []
  (str/split-lines (u/run-cmd ["jj" "bookmark" "list"
                               "-T" "name ++ \"\\n\""])))

(comment
  (get-bookmarks)
  (clojure.pprint/pprint
    (get-changes))
  (get-commit-sha "zo"))
