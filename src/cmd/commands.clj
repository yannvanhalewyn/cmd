(ns cmd.commands
  (:require
    [cmd.jj :as jj]
    [cmd.ui :as ui]
    [cmd.utils :as u]))

(defn- select-jj-change [& [{:keys [extra-changes]}]]
  (let [selection (ui/select (concat (jj/get-changes) extra-changes)
                    {:render-candidate
                     (fn [{:keys [change-id description _bookmarks]}]
                       (format "%s %s %s"
                         (if (:current-change change-id)
                           jj/current-change-icon
                           jj/graph-node-icon)
                         (u/colorize :cyan change-id)
                         description))})]
    (or (:change-id selection)
        (throw (ex-info "Invalid chang-id" selection)))))

(defn- diff-with-change-picker []
  (let [change-id (select-jj-change)]
    (if-let [commit-sha (jj/get-commit-sha change-id)]
      (u/shell-out ["nvim" "-c" (str "DiffviewOpen " commit-sha "^!")]
        {:echo? true})
      (throw (ex-info "Could not find commit SHA"
               {:change-id change-id})))))

(defn- describe-with-change-picker []
  (let [change-id (select-jj-change {:prompt "Select ref to describe: "})]
    (u/shell-out ["jj" "describe" "-r" change-id]
      {:echo? true})))

(defn- squash-with-change-picker []
  (let [change-id (select-jj-change {:prompt "Select ref to squash into parent: "})]
    (u/shell-out ["jj" "squash" "-f" change-id "-t" (str change-id "-")]
      {:echo? true})))

(defn- squash-with-change-picker-with-parent-picker []
  (let [change-id (select-jj-change {:prompt "Select ref to squash: "})
        parent-id (select-jj-change {:prompt "Select ref to squash onto: "
                                     :extra-changes [{:change-id (str change-id "-")
                                                      :description "(parent of selected change)"}]})]
    (u/shell-out ["jj" "squash" "-f" change-id "-t" parent-id]
      {:echo? true})))

(defn- split-with-change-picker []
  (let [change-id (select-jj-change {:prompt "Select ref to split: "})]
    (u/shell-out ["jj" "split" "-i" "-r" change-id]
      {:echo? true})))

(def commands
  [;; Jujutsu
   {:name "Describe"
    :category "Jujutsu"
    :cmd ["jj" "describe"]}
   {:name "Describe +change-picker"
    :category "Jujutsu"
    :cmd describe-with-change-picker}
   {:name "Diff"
    :category "Jujutsu"
    :cmd diff-with-change-picker}

   {:name "Squash"
    :category "Jujutsu"
    :cmd ["jj" "squash"]}
   {:name "Squash +change-picker"
    :category "Jujutsu"
    :cmd squash-with-change-picker}
   {:name "Squash +change-picker +parent-picker"
    :category "Jujutsu"
    :cmd squash-with-change-picker-with-parent-picker}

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
