(ns lint-eastwood
  (:require [helper.shell :as shell]
            [lread.status-line :as status]))

(defn lint []
  (status/line :head "eastwood: linting")
  (shell/clojure "-M:test:isolated:eastwood"))

(defn task
  [_opts]
  (lint))
