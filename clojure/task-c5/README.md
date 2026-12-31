# Task C5

Solve the “dining philosophers” problem using Clojure’s STM. Each fork must be represented by a ref with a
counter inside that shows how many times the given fork was in use.
A number of philosophers, length of thinking and dining periods and their number must be configurable.
Measure the efficiency of the solution in terms of overall execution time and number of transaction restarts
(atom counter could be used for this).
Experiment with even and odd numbers of philosophers. Try to achieve live-lock scenario.

## Usage

[Leiningen](https://leiningen.org/) must be installed.

```
cd clojure/task-c5
lein repl
```

```clojure
(run-philosophers {:n-phil 5 :t-think 10 :t-dine 50 :n-dine 10})
;; => {:n-phil 5
;;     :elapsed-ms ...
;;     :attempts ...
;;     :restarts ...
;;     :fork-uses [...]
;;     :uses-ok? true}
```

Even vs odd:

```clojure
(doseq [n [4 5 10 11]]
  (println (run-philosophers {:n-phil n :t-think 10 :t-dine 50 :n-dine 10})))
```
