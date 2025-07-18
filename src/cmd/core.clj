(ns cmd.core
  (:require
    [babashka.process :as p]
    [cmd.commands :as commands]
    [cmd.ui :as ui]
    [cmd.utils :as u]))

(defn -main [& args]
  (try
    (if-let [{:keys [cmd]}
             (ui/select commands/commands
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
  (->> (p/pipeline
         (-> (p/process "ls") (p/process "bat" {:out :string})))
    (mapv :out)
    (last)
    (deref)))

(comment
  (->
    (p/pipeline
      (-> (p/process "ls")
        (p/process "cat" {:inherit true})))
    last
    :out
    slurp))
