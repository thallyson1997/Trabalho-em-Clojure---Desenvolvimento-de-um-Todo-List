(ns frontend.core
  (:require [reagent.core :as r]
            [reagent.dom :as rdom]
            [ajax.core :refer [GET POST PUT DELETE]]))

;; State
(def todos (r/atom []))
(def new-todo-text (r/atom ""))

(def api-url "http://localhost:3000/api/todos")

;; API Calls
(defn fetch-todos! []
  (GET api-url
       {:handler (fn [response]
                   (reset! todos response))
        :error-handler (fn [error]
                         (js/console.error "Error fetching todos:" error))}))

(defn add-todo! []
  (when-not (empty? @new-todo-text)
    (POST api-url
          {:params {:text @new-todo-text}
           :format :json
           :response-format :json
           :keywords? true
           :handler (fn [_response]
                      (reset! new-todo-text "")
                      (fetch-todos!))
           :error-handler (fn [error]
                            (js/console.error "Error adding todo:" error))})))

(defn toggle-todo! [id]
  (PUT (str api-url "/" id "/toggle")
       {:headers {"Content-Type" "application/json"}
        :format :json
        :response-format :json
        :keywords? true
        :handler (fn [_response]
                   (fetch-todos!))
        :error-handler (fn [error]
                         (js/console.error "Error toggling todo:" error))}))

(defn delete-todo! [id]
  (DELETE (str api-url "/" id)
          {:handler (fn [_response]
                      (fetch-todos!))
           :error-handler (fn [error]
                            (js/console.error "Error deleting todo:" error))}))

(defn todo-input []
  [:div.todo-input
   [:input {:type "text"
            :value @new-todo-text
            :placeholder "Digite uma nova tarefa..."
            :on-change #(reset! new-todo-text (-> % .-target .-value))
            :on-key-press #(when (= (.-key %) "Enter")
                            (add-todo!))}]
   [:button {:on-click add-todo!}
    "Adicionar"]])

(defn todo-item [todo]
  (let [todo-id (or (:id todo) (get todo "id"))
        text-val (or (:text todo) (get todo "text") "SEM TEXTO")
        completed-val (let [c (or (:completed todo) (get todo "completed"))]
                        (boolean c))]
    [:div.todo-item {:key todo-id}
     [:input {:type "checkbox"
              :checked completed-val
              :on-change #(toggle-todo! todo-id)}]
     [:span {:class (when completed-val "completed")}
      text-val]
     [:button {:on-click #(delete-todo! todo-id)}
      "Deletar"]]))

(defn todo-list []
  [:div.todo-list
   (if (empty? @todos)
     [:p {:style {:text-align "center" :color "#999"}}
      "Nenhuma tarefa ainda. Adicione uma acima!"]
     (for [todo @todos]
       ^{:key (:id todo)}
       [todo-item todo]))])

(defn app []
  [:div
   [:h1 "Todo List - Clojure"]
   [todo-input]
   [todo-list]])

(defn init! []
  (fetch-todos!)
  (rdom/render [app]
               (.getElementById js/document "app")))
