(defproject com.hyperphor/tunamelt "0.2.0"
  :description "Schemaless persistence layer for hand-made objects"
  :url "https://github.com/hyperphor/tunamelt"
  :license {:name "Apache 2 License"
            :url "https://opensource.org/licenses/Apache-2.0"}
  :deploy-repositories [["clojars" {:sign-releases false
                                    :username :env/clojars_username
                                    :password :env/clojars_password}]]
  :dependencies [[org.clojure/clojure "1.12.3"]
                 [environ "1.2.0"]
                 [org.clojure/data.json "2.5.2"]
                 [com.github.seancorfield/next.jdbc "1.3.1048"]
                 [org.xerial/sqlite-jdbc "3.46.1.3"]]
  :source-paths ["src/clj" "src/cljc" "src/cljs"]
  :test-paths ["test/clj"]
  :plugins [[lein-codox "0.10.8"]]
  ;; --add-opens is needed for codox to run
  :jvm-opts ["--enable-native-access=ALL-UNNAMED" "--add-opens" "java.base/java.lang=ALL-UNNAMED"]
  ;; clojurescript is only for codox's cljs pass; the cljs build itself uses shadow-cljs.
  :profiles {:dev {:dependencies [[org.clojure/clojurescript "1.12.42"]]}}
  :codox {:output-path "docs"
          :language :clojure
          :metadata {:doc/format :markdown}
          :source-uri "https://github.com/hyperphor/tunamelt/blob/main/{filepath}#L{line}"})
