(ns unused-deps
  (:require [babashka.tasks :as t]
            [clj-commons.format.table :as table]
            [lread.status-line :as status]))

(defn task [_opts]
  (let [;; manually update explanations as needed
        explanations {'commons-logging/commons-logging  "ikcy but: legacy dep still included to avoid breaking existing apps that depend on it transitively"
                      'org.apache.commons/commons-lang3 "brought in by org.apache.maven.resolver/maven-resolver-impl, override to address CVE-2025-48924"
                      'org.codehaus.plexus/plexus-utils "brought in by various maven deps, override to address CVE-2025-67030"
                      'org.codehaus.plexus/plexus-xml   "optional dep of plexus-utils must be explicitly included"
                      'org.apache.maven.wagon/wagon-ssh "this wagon is not explicitly referenced by code, but removing it would be a breaking change for existing apps that depend on it transitively"}
        unused-deps (->> (t/exec 'borkdude.unused-deps/unused-deps
                               {:source-paths ["src/main/clojure"]})
                         :unused-deps
                         sort
                         (mapv (fn [d] (-> {:dep (str d)}
                                           (assoc :explanation (get explanations (first d)))))))]
    (status/line :detail "Dependencies that do not seem to be referenced by code")
    (status/line :detail "NOTE: Update explanation in bb.edn as you see fit")
    (status/line :detail "")
    (table/print-table [{:key :dep         :title-align :left :title "Dependency"  :align :left}
                        {:key :explanation :title-align :left :title "Explanation" :align :left}]
                       unused-deps)
    (status/line :detail "Total unused deps with no explanation: %d" (count (filter (fn [r] (-> r :explanation nil?)) unused-deps)))))
