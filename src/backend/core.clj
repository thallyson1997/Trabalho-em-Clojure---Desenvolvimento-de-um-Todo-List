(ns backend.core
  (:require [ring.adapter.jetty :as jetty]
            [reitit.ring :as ring]
            [ring.middleware.json :refer [wrap-json-response wrap-json-body]]
            [ring.middleware.cors :refer [wrap-cors]]))

(defn hello-handler [_request]
  {:status 200
   :headers {"Content-Type" "application/json"}
   :body {:message "Hello World"}})

(def app
  (ring/ring-handler
    (ring/router
      [["/api/hello" {:get hello-handler}]])
    (ring/create-default-handler)))

(defn start-server []
  (jetty/run-jetty
    (-> app
        (wrap-json-response)
        (wrap-json-body {:keywords? true}))
    {:port 3000
     :join? false}))

(defn -main [& _args]
  (println "Starting server on port 3000...")
  (start-server)
  (println "Server started! Visit http://localhost:3000/api/hello"))
