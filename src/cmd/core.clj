(ns cmd.core
  (:require
    [babashka.process :as p]
    [clojure.string :as str]
    [cmd.utils :as u]))

;; jj help -k templates | glow -p

;;jj log -r 'trunk()::@'
;; -T 'change_id.shortest(8) ++ " " ++ description ++ " " ++ bookmarks'

(defn split-with-change-picker []
  (let [changes [1 2 3]]
    (u/shell-out ["echo" (str/join "\n" changes) "|" "fzf"])))

(def commands
  [{:name "Describe"
    :category "Jujutsu"
    :cmd ["jj" "describe"]}
   {:name "Split describe +change-picker"
    :category "Jujutsu"
    :cmd ["jj" "describe"]}
   {:name "Split interactive"
    :category "Jujutsu"
    :cmd ["jj" "split" "-i"]}
   {:name "Split interactive +change-picker"
    :category "Jujutsu"
    :cmd ["jj" "split"]}
   {:name "Make Pull Request"
    :category "Github"
    :cmd ["jj" "split"]}
   {:name "Sync"
    :category "Pr Stack"
    :cmd ["prstack" "sync"]}
   {:name "Create Pull Requests"
    :category "Pr Stack"
    :cmd ["prstack" "create"]}
   {:name "List Bookmark Tree"
    :category "Pr Stack"
    :cmd ["prstack" "list" "--include-prs"]}])

(defn select [options {:keys [render-candidate]}]
  (let [rendered-candidates (map render-candidate options)
        p (p/process "fzf --tmux"
            {:in (str/join "\n" rendered-candidates)
             :out :string})
        _ (p/check p)
        selection (str/trim @(:out p))
        selected-option (nth options (.indexOf rendered-candidates selection))]
    selected-option))

(comment
  (->
    (p/pipeline
      (-> (p/process "ls")
        (p/process "cat" {:inherit true})))
    last
    :out
    slurp))

(defn -main [& args]
  (try
    (if-let [cmd (select commands
                   {:render-candidate
                    (fn [command]
                      (format "[%s] %s"
                        (:category command)
                        (:name command)))})]
      (u/shell-out (:cmd cmd))
      (throw (ex-info "Unknown command" {})))
    (catch Exception e
      (when-let [msg (not-empty (.getMessage e))]
        (println (u/colorize :red "ERROR: ") msg))
      (println "Exiting")
      (System/exit 1))))

(comment
  (+ 1 2)
  (deref (last (mapv :out (p/pipeline (-> (p/process "ls") (p/process "bat" {:out :string})))))))
