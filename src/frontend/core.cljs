(ns frontend.core
  (:require [reagent.core :as r]
            [reagent.dom :as rdom]))

;; Local state
(def todos (r/atom []))
(def next-id (atom 1))
(def new-todo-text (r/atom ""))

(defn add-todo! []
  (when-not (empty? @new-todo-text)
    (swap! todos conj {:id @next-id
                       :text @new-todo-text
                       :completed false})
    (swap! next-id inc)
    (reset! new-todo-text "")))

(defn toggle-todo! [id]
  (swap! todos
         (fn [todos]
           (mapv (fn [todo]
                   (if (= (:id todo) id)
                     (update todo :completed not)
                     todo))
                 todos))))

(defn delete-todo! [id]
  (swap! todos (fn [todos] (filterv #(not= (:id %) id) todos))))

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
  [:div.todo-item {:key (:id todo)}
   [:input {:type "checkbox"
            :checked (:completed todo)
            :on-change #(toggle-todo! (:id todo))}]
   [:span {:class (when (:completed todo) "completed")}
    (:text todo)]
   [:button {:on-click #(delete-todo! (:id todo))}
    "Deletar"]])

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
  (rdom/render [app]
               (.getElementById js/document "app")))
