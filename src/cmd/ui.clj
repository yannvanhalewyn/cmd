(ns cmd.ui
  (:require
   [babashka.process :as p]
   [clojure.string :as str]))

(defn- strip-ansi
  "FZF selection output strips ansi, so in order to both display colored
  options and match the selection back to the original option, we need to strip
  the ANI from the selection"
  [s]
  (str/replace s #"\u001b\[[0-9;]*m" ""))

(defn select [options & [{:keys [render-candidate prompt]
                          :or {render-candidate identity}}]]
  (let [rendered-candidates (map render-candidate options)
        p (p/process (cond-> ["fzf" ;; "--tmux"
                              "--layout" "reverse"
                              "--ansi"]
                       prompt (concat ["--prompt" prompt]))
            {:in (str/join "\n" rendered-candidates)
             :out :string})
        _ (p/check p)
        selection (str/trim @(:out p))
        selection-stripped (strip-ansi selection)
        rendered-stripped (map strip-ansi rendered-candidates)
        selected-option (nth options (.indexOf rendered-stripped selection-stripped))]
    selected-option))
