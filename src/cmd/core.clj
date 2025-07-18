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
  [{:name "Split interactive"
    :category "JJ"
    :cmd ["jj" "split" "-i"]}
   {:name "Split interactive"
    :category "JJ"
    :cmd ["jj" "split" "-i"]}
   {:name "Split interactive +change-picker"
    :category "JJ"
    :cmd ["jj" "split"]}])

(defn select [options]
  (println
    (let [p (p/pipeline
              (-> (p/process ["echo" (str/join "\n" options)])
                (p/process "fzf" {:inherit true})))]
      (run! p/check p)
      (println (:out (last p))))))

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
              (format "%s: %s"
                (u/colorize :cyan (:category command))
                (:name command))))
    (catch Exception e
      (println (u/colorize :red "ERROR: ") (.getMessage e))
      (println "\n---\n")
      (println e))))

(comment
  (+ 1 2)
  (deref (last (mapv :out (p/pipeline (-> (p/process "ls") (p/process "bat" {:out :string})))))))
