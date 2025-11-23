(ns backend.core
  (:require [ring.adapter.jetty :as jetty]
            [reitit.ring :as ring]
            [ring.middleware.json :refer [wrap-json-response wrap-json-body]]
            [ring.middleware.cors :refer [wrap-cors]]))

;; In-memory database
(def todos-db (atom {}))
(def next-id (atom 1))

(defn get-todos [_request]
  {:status 200
   :body (vals @todos-db)})

(defn create-todo [request]
  (let [todo-text (get-in request [:body :text])
        id @next-id
        new-todo {:id id
                  :text todo-text
                  :completed false}]
    (swap! next-id inc)
    (swap! todos-db assoc id new-todo)
    {:status 201
     :body new-todo}))

(defn toggle-todo [request]
  (let [id (Integer/parseInt (get-in request [:path-params :id]))]
    (if (contains? @todos-db id)
      (do
        (swap! todos-db update-in [id :completed] not)
        {:status 200
         :body (get @todos-db id)})
      {:status 404
       :body {:error "Todo not found"}})))

(defn delete-todo [request]
  (let [id (Integer/parseInt (get-in request [:path-params :id]))]
    (if (contains? @todos-db id)
      (do
        (swap! todos-db dissoc id)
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
  (println "Starting server on port 3000...")
  (start-server)
  (println "Server started! API available at http://localhost:3000/api/todos"))
