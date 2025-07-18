(ns cmd.core
  (:require
    [babashka.process :as p]
    [cmd.jj :as jj]
    [cmd.ui :as ui]
    [cmd.utils :as u]))

;; jj help -k templates | glow -p

(defn split-with-change-picker []
  (let [selection (ui/select (jj/get-changes))]
    (println selection)))

(def commands
  [;; Jujutsu
   {:name "Describe"
    :category "Jujutsu"
    :cmd ["jj" "describe"]}
   {:name "Split describe +change-picker"
    :category "Jujutsu"
    :cmd split-with-change-picker}
   {:name "Split interactive"
    :category "Jujutsu"
    :cmd ["jj" "split" "-i"]}
   {:name "Split interactive +change-picker"
    :category "Jujutsu"
    :cmd ["jj" "split"]}

   ;; Git / Github
   {:name "Make Pull Request"
    :category "Github"
    :cmd ["prnew"]}

   ;; Pr Stack
   {:name "Sync"
    :category "Pr Stack"
    :cmd ["prstack" "sync"]}
   {:name "Create Pull Requests"
    :category "Pr Stack"
    :cmd ["prstack" "create"]}
   {:name "List Bookmark Tree"
    :category "Pr Stack"
    :cmd ["prstack" "list" "--include-prs"]}])

(defn -main [& args]
  (try
    (if-let [{:keys [cmd]}
             (ui/select commands
               {:render-candidate
                (fn [command]
                  (format "[%s] %s"
                    (:category command)
                    (:name command)))})]
      (cond
        (or (vector? cmd)
            (string? cmd))
        (u/shell-out cmd {:echo? true})

        (fn? cmd) (cmd))
      (throw (ex-info "Unknown command" {})))
    (catch Exception e
      (when-let [msg (not-empty (.getMessage e))]
        (println (u/colorize :red "ERROR: ") msg))
      (println "Exiting")
      (System/exit 1))))

(comment
  (+ 1 2)
  (deref (last (mapv :out (p/pipeline (-> (p/process "ls") (p/process "bat" {:out :string})))))))

(comment
  (->
    (p/pipeline
      (-> (p/process "ls")
        (p/process "cat" {:inherit true})))
    last
    :out
    slurp))
