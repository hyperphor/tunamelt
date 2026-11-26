(ns hyperphor.tunamelt.uri
  "Object naming: hyperphor://<realm>/<type>/<id>."
  (:require [clojure.string :as str]))

;;; The URI format lives only here; storage keeps realm/type/id as separate columns.

(def scheme "hyperphor")

(def ^:private uri-re #"hyperphor://([^/]+)/([^/]+)/(.+)")

(defn full-uri?
  "True if s looks like a full object URI (vs. a bare type)."
  [s]
  (and (string? s) (str/includes? s "://")))

(defn format-uri
  "Build a URI string from {:realm :type :id}."
  [{:keys [realm type id]}]
  (str scheme "://" realm "/" type "/" id))

(defn parse-uri
  "Parse a URI string into {:realm :type :id}; throws if malformed."
  [s]
  (if-let [[_ realm type id] (re-matches uri-re (str s))]
    {:realm realm :type type :id id}
    (throw (ex-info "Malformed tunamelt URI" {:uri s}))))

(defn ref?
  "True if x is a well-formed object URI string, i.e. a reference."
  [x]
  (and (string? x)
       (some? (re-matches uri-re x))))

(defn new-id
  "A fresh random uuid string for a new object id."
  []
  (str (random-uuid)))
