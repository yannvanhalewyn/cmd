(ns cmd.ui
  (:require
   [babashka.process :as p]
   [clojure.string :as str]))

(defn select [options & [{:keys [render-candidate]
                          :or {render-candidate identity}}]]
  (let [rendered-candidates (map render-candidate options)
        p (p/process "fzf" ;; ["fzf" "--tmux"]
            {:in (str/join "\n" rendered-candidates)
             :out :string})
        _ (p/check p)
        selection (str/trim @(:out p))
        selected-option (nth options (.indexOf rendered-candidates selection))]
    selected-option))
