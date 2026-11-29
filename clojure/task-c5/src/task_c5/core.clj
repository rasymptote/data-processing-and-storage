(ns task-c5.core)

(defn make-forks [n-phil]
  (vec (repeatedly n-phil #(ref 0))))

(defn philosopher [fork-l fork-r n-starts t-think t-dine n-dine]
  (dotimes [_ n-dine]
    (Thread/sleep (long t-think))
    (dosync
      (swap! n-starts inc)
      (alter fork-l inc)
      (alter fork-r inc)
      (Thread/sleep (long t-dine)))))

(defn run-philosophers [{:keys [n-phil t-think t-dine n-dine]}]
  (let [forks    (make-forks n-phil)
        n-starts (atom 0)
        start    (System/nanoTime)
        workers  (mapv (fn [i]
                         (future
                           (philosopher (forks i)
                                        (forks (mod (inc i) n-phil))
                                        n-starts
                                        t-think t-dine n-dine)))
                       (range n-phil))]
    (run! deref workers)
    (let [n-meals (* n-phil n-dine)
          uses    (mapv deref forks)]
      {:n-phil     n-phil
       :elapsed-ms (long (/ (- (System/nanoTime) start) 1e6))
       :attempts   @n-starts
       :restarts   (- @n-starts n-meals)
       :fork-uses  uses
       :uses-ok?   (= (* 2 n-meals) (reduce + uses))})))
