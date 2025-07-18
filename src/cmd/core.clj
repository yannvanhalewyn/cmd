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
  [{:name "Split describe"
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
    :cmd ["jj" "split"]}])

(defn select [options]
  (let [p (p/process "fzf --tmux"
            {:in (str/join "\n" options)
             :out :string})]
    (p/check p)
    (println @(:out p))))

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
    (select (for [command commands]
              (format "[%s] %s"
                (:category command)
                (:name command))))
    (catch Exception e
      (println (u/colorize :red "ERROR: ") (.getMessage e))
      (println "\n---\n")
      (println e))))

(comment
  (+ 1 2)
  (deref (last (mapv :out (p/pipeline (-> (p/process "ls") (p/process "bat" {:out :string})))))))
