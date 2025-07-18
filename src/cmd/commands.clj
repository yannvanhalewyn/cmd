(ns cmd.commands
  (:require
    [cmd.jj :as jj]
    [cmd.ui :as ui]))

(defn- split-with-change-picker []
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
    :cmd split-with-change-picker}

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

