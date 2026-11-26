;;; Tunamelt usage, JVM. Evaluate form by form at a REPL, or run the whole file:
;;;   lein run -m clojure.main usage.clj
;;; Uses a scratch database under target/; ClojureScript notes are at the end.

(require '[hyperphor.tunamelt.core :as t])

(def db "target/usage.db")
(doseq [suffix ["" "-wal" "-shm"]] (.delete (java.io.File. (str db suffix))))

;;; Configure: a SQLite path (or any Store) and the default realm.
;;; Without this, env TUNAMELT_DB (default "tunamelt.db") and TUNAMELT_REALM (default "default").
(t/configure! {:store db :realm "demo"})

;;; put / get. A full URI names the object; a bare type gets a fresh uuid in the configured realm.
(t/put "hyperphor://demo/prompt/summarize" {:text "Summarize: {{doc}}" :tags ["llm" "short"]})
;=> {:uri "hyperphor://demo/prompt/summarize", :obj {...}, :meta {:realm "demo" :type "prompt" ... :created .. :updated ..}}

(def log-uri (:uri (t/put "log" {:query "select 1" :ok false :status :failed})))

(t/get "hyperphor://demo/prompt/summarize")
;=> {:text "Summarize: {{doc}}", :tags ["llm" "short"]}

(t/get log-uri)
;=> {:query "select 1", :ok false, :status "failed"}   ; keyword values come back as strings

(t/get-entry log-uri)                     ; object plus :uri and :meta

;;; Versioning. Mode is fixed when the object is created; changing it throws.
(t/put "hyperphor://demo/prompt/greet" {:text "Hello"} {:mode :append-only})
(t/put "hyperphor://demo/prompt/greet" {:text "Hello, {{name}}"})
(map (comp :text :obj) (t/history "hyperphor://demo/prompt/greet"))
;=> ("Hello, {{name}}" "Hello")

;;; find: by type, newest first, with realm / time / top-level attribute filters.
(t/find "prompt")
(t/find "log" {:attrs {:ok false} :limit 20})
(t/find "prompt" {:attrs {:tags "llm"}})           ; scalar matches any element of an array
(t/find "prompt" {:attrs {:tags ["llm" "short"]}}) ; vector: all must be present
(t/find "prompt" {:attrs {:tags nil}})             ; nil: attribute absent
(t/find "log" {:attrs {:status :failed}})          ; :failed and "failed" both match
(t/find "log" {:realm "demo" :since #inst "2026-01-01"})

;;; Bulk load in one transaction.
(t/put-many [["block" {:text "Heidegger on technology" :page "hyperphor://demo/page/tech"}]
             ["block" {:text "A café in Paris"         :page "hyperphor://demo/page/tech"}]
             ["hyperphor://demo/page/tech" {:title "Technology"}]])

;;; Types
(t/types)                                 ;=> ("block" "log" "page" "prompt")
(t/types {:counts? true :realm "demo"})   ;=> {"block" 2, "log" 1, "page" 1, "prompt" 2}

;;; Relations: any attribute value that is a hyperphor:// URI.
(def a-block (:uri (first (t/find "block"))))
(t/refs a-block)                          ;=> {:page ["hyperphor://demo/page/tech"]}
(map :uri (t/referrers "hyperphor://demo/page/tech"))           ; both blocks
(t/referrers "hyperphor://demo/page/tech" {:attr :page :type "block"})

;;; Full-text search: every word as a prefix, case- and diacritic-insensitive, best first.
(map (juxt :uri :snippet) (t/search "heidegger tech"))
;=> (["hyperphor://demo/block/..." "«Heidegger» on «technology»"])
(t/search "cafe" {:type "block" :limit 5})
(t/search "\"on technology\" OR paris" {:raw? true})  ; FTS5 syntax (SQLite only)

;;; delete removes the object and its history.
(t/delete log-uri)                        ;=> true
(t/get log-uri)                           ;=> nil

;;; ClojureScript (IndexedDB): the same API, but every call returns a Promise.
(comment
  (require '[hyperphor.tunamelt.core :as t])
  (t/configure! {:store "my-db" :realm "demo"})   ; IndexedDB database name (default "tunamelt")
  (-> (t/put "hyperphor://demo/prompt/summarize" {:text "Summarize: {{doc}}"})
      (.then #(t/find "prompt" {:attrs {:text "Summarize: {{doc}}"}}))
      (.then #(js/console.log (clj->js (map :uri %))))))
