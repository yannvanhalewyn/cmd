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

(defn select [options & [{:keys [render-candidate prompt header preview]
                          :or {render-candidate identity}}]]
  (let [rendered-candidates (map render-candidate options)
        p (p/process (cond-> ["fzf" ;; "--tmux"
                              "--layout" "reverse"
                              "--ansi"
                              "--info" "hidden"]
                       prompt (concat ["--prompt" prompt])
                       preview (concat ["--preview" preview])
                       header (concat ["--header" header]))
            {:in (str/join "\n" rendered-candidates)
             :out :string})
        _ (p/check p)
        selection (str/trim @(:out p))
        selection-stripped (strip-ansi selection)
        rendered-stripped (map (comp strip-ansi str/trim) rendered-candidates)
        idx (.indexOf rendered-stripped selection-stripped)]
    (when-not (= idx -1)
      (nth options idx))))
