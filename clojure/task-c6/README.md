# Task C6

Given a map of air routes, limited number of tickets and particular ticket price for each route, implement a
program that simulate concurrent booking for tickets.
Typically, there are no direct routes to reach the destination desired by a customer, so transfers are
necessary. Each customer would like to either book the tickets atomically for all the necessary routes or be
notified that it is impossible. Use transactions (STM) to achieve the atomicity.
Lower price is preferred (even at cost of more transfers).
The skeleton code with some missing parts is provided. Complete it, measure the efficiency in terms of
transaction (re-)starts and try to tune timeouts to satisfy all the customers.

## Usage

[Leiningen](https://leiningen.org/) must be installed.

```
cd clojure/task-c6
lein repl
```

```clojure
(run)
;; City1->City3: N bookings
;; ...
;; Total (re-)starts: ...
;; recompile the namespace to reset ticket refs
```
