(ns cmd.commands
  (:require
    [cmd.jj :as jj]
    [cmd.ui :as ui]
    [cmd.utils :as u]))

(defn- select-jj-change [& [{:keys [extra-changes prompt]}]]
  (let [selection (ui/select (concat extra-changes (jj/get-changes))
                    {:prompt prompt
                     :preview (str "echo {} | awk '{ print $2}' "
                                   "| xargs jj show --stat --color=always")
                     :render-candidate
                     (fn [change]
                       (format "%s %s %s %s"
                         (:graph-section change "")
                         (u/colorize :cyan (:change-id change))
                         (or (:description change)
                             (u/colorize :gray "(no description)"))
                         (when-let [bookmarks (:bookmarks change)]
                           (u/colorize :blue bookmarks))))})]
    (or (:change-id selection)
        (throw (ex-info "Invalid change-id" selection)))))

(defn- diff-with-change-picker []
  (let [change-id (select-jj-change {:prompt "Select ref to diff: "})]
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

(defn- rebase-single-change []
  (let [change-id (select-jj-change {:prompt "Select ref to rebase: "})
        parent-id (select-jj-change {:prompt "Select ref to rebase onto: "})
        after? (= (ui/select ["Yes" "No"] {:prompt "Rebase after?: "})
                  "Yes")]
    (u/run-cmd ["jj" "rebase" "-r" change-id (if after? "-A" "-d") parent-id]
      {:echo? true})))

(defn- rebase-section []
  (let [source-id (select-jj-change {:prompt "Select start reference to rebase from: "})
        parent-id (select-jj-change {:prompt "Select ref to rebase onto: "})
        after? (= (ui/select ["Yes" "No"] {:prompt "Rebase after?: "})
                  "Yes")]
    (u/run-cmd ["jj" "rebase" "-s" source-id (if after? "-A" "-d") parent-id]
      {:echo? true})))

(defn- rebase-branch []
  (let [source-id (ui/select (jj/get-bookmarks)
                    {:prompt "Select branch to rebase: "})
        parent-id (select-jj-change {:prompt "Select ref to rebase onto: "}
                    ;; TODO these extra changes are not being suggested yet
                    {:extra-changes [{:change-id "master" :description "master"}]})
        after? (= (ui/select ["Yes" "No"] {:prompt "Rebase after?: "})
                  "Yes")]
    (u/run-cmd ["jj" "rebase" "-s" source-id (if after? "-A" "-d") parent-id]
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
   {:name "Squash +interactive"
    :category "Jujutsu"
    :cmd ["jj" "squash" "-i"]}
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

   {:name "Rebase single change"
    :category "Jujutsu"
    :cmd rebase-single-change}
   {:name "Rebase section"
    :category "Jujutsu"
    :cmd rebase-section}
   {:name "Rebase branch"
    :category "Jujutsu"
    :cmd rebase-branch}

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
