(ns cmd.utils
  (:require
    [babashka.process :as p]
    [clojure.string :as str]))

(def colors
  {:reset "\033[0m"
   :bold "\033[1m"
   :green "\033[32m"
   :blue "\033[34m"
   :yellow "\033[33m"
   :cyan "\033[36m"
   :red "\033[31m"
   :gray "\033[90m"})

(defn colorize [color text]
  (str (colors color) text (colors :reset)))

(defn run-cmd [cmd & [{:keys [echo?]}]]
  (when echo?
    (println (colorize :gray (str "$ " (str/join " " cmd)))))
  (-> (p/process cmd {:out :string})
    p/check
    :out
    str/trim))

(defn shell-out [cmd & [{:keys [echo?]}]]
  (when echo?
    (println (colorize :gray (str "$ " (str/join " " cmd)))))
  (-> (p/shell cmd {:inherit :true})
    p/check))

(defn ssubs "Safe subs"
  ([s start end]
   (when (and s (<= start (count s)) (<= end (count s)))
     (subs s start end)))
  ([s start]
   (when (and s (<= start (count s)))
     (subs s start))))

(defn right-pad [s width]
  (format (str "%-" width "s") s))

(comment
  (ssubs "foo" 0 5)
  (right-pad "foo" 4))
