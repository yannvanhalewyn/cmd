(ns cmd.core
  (:require
    [cmd.commands :as commands]
    [cmd.ui :as ui]
    [cmd.utils :as u]))

(defn- render-command [command max-category-width]
  (format "%s %s"
    (u/colorize :cyan
      (u/right-pad (:category command) max-category-width))
    (:name command)))

(defn -main [& _args]
   (let [max-category-width (apply max (map (comp count :category) commands/commands))]
     (try
       (if-let [{:keys [cmd]} (ui/select commands/commands
                                {:render-candidate #(render-command % max-category-width)
                                 :header "Select command"})]
         (cond
           (or (vector? cmd) (string? cmd))
           (u/shell-out cmd {:echo? true})

           (fn? cmd) (cmd))
         (throw (ex-info "Unknown command" {})))
       (catch Exception e
         (when-let [msg (not-empty (ex-message e))]
           (println (u/colorize :red "ERROR: ") msg))
         (println "Exiting...")
         (System/exit 1)))))
