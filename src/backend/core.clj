(ns backend.core
  (:require [ring.adapter.jetty :as jetty]
            [reitit.ring :as ring]
            [ring.middleware.json :refer [wrap-json-response wrap-json-body]]
            [ring.middleware.cors :refer [wrap-cors]]
            [next.jdbc :as jdbc]
            [next.jdbc.sql :as sql]
            [next.jdbc.result-set :as rs]))

;; Database configuration
(def db-spec {:dbtype "sqlite" :dbname "todos.db"})

(defn init-db! []
  (jdbc/execute! db-spec
    ["CREATE TABLE IF NOT EXISTS todos (
       id INTEGER PRIMARY KEY AUTOINCREMENT,
       text TEXT NOT NULL,
       completed INTEGER DEFAULT 0)"]))

(defn get-todos [_request]
  (let [todos (sql/query db-spec ["SELECT * FROM todos"] 
                         {:builder-fn rs/as-unqualified-lower-maps})]
    {:status 200
     :body (mapv (fn [todo]
                   {:id (:id todo)
                    :text (:text todo)
                    :completed (= 1 (:completed todo))})
                 todos)}))

(defn create-todo [request]
  (let [todo-text (get-in request [:body :text])
        result (sql/insert! db-spec :todos {:text todo-text :completed 0})
        new-id (get result :last-insert-rowid)
        new-todo {:id new-id
                  :text todo-text
                  :completed false}]
    {:status 201
     :body new-todo}))

(defn toggle-todo [request]
  (let [id (Integer/parseInt (get-in request [:path-params :id]))
        existing (sql/get-by-id db-spec :todos id {:builder-fn rs/as-unqualified-lower-maps})]
    (if existing
      (let [new-completed (if (= 1 (:completed existing)) 0 1)]
        (sql/update! db-spec :todos {:completed new-completed} {:id id})
        {:status 200
         :body {:id id
                :text (:text existing)
                :completed (= 1 new-completed)}})
      {:status 404
       :body {:error "Todo not found"}})))

(defn delete-todo [request]
  (let [id (Integer/parseInt (get-in request [:path-params :id]))
        existing (sql/get-by-id db-spec :todos id {:builder-fn rs/as-unqualified-lower-maps})]
    (if existing
      (do
        (sql/delete! db-spec :todos {:id id})
        {:status 204})
      {:status 404
       :body {:error "Todo not found"}})))

(def app
  (ring/ring-handler
    (ring/router
      [["/api/todos" {:get get-todos
                      :post create-todo}]
       ["/api/todos/:id/toggle" {:put toggle-todo}]
       ["/api/todos/:id" {:delete delete-todo}]])
    (ring/create-default-handler)))

(defn start-server []
  (jetty/run-jetty
    (-> app
        (wrap-json-response)
        (wrap-json-body {:keywords? true})
        (wrap-cors :access-control-allow-origin [#"http://localhost:8280"]
                   :access-control-allow-methods [:get :post :put :delete]
                   :access-control-allow-headers ["Content-Type"]))
    {:port 3000
     :join? false}))

(defn -main [& _args]
  (println "Initializing database...")
  (init-db!)
  (println "Starting server on port 3000...")
  (start-server)
  (println "Server started! API available at http://localhost:3000/api/todos"))
