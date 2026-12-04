(ns outdated
  (:require [antq.core :as antq]
            [lread.status-line :as status]))

(defn task [_opts]
  (status/line :head "Checking Clojure deps & Github Actions")
  (with-redefs [antq/system-exit (fn [_])]
    (antq/-main))
  (status/line :warn (str
                      "Do be sure there is a good reason to ugprade org.apache.maven.* deps\n"
                      "and any of its transient dep CVE-addressing overrides.")))
