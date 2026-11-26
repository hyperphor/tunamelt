#!/bin/sh
# Codox API docs: JVM into docs/, ClojureScript into docs/cljs/. CI publishes docs/ to GitHub Pages.
set -e
rm -rf docs
lein codox
lein update-in :codox merge '{:language :clojurescript :output-path "docs/cljs"}' -- codox
