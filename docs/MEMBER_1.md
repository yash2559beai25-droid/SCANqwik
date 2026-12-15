# Member 1 — Models, OOP & Multithreading (Units 1 & 5)

**Course:** Programming in Java (`25CSE0202`)  
**Project:** SCANqwik – Smart Shopping and Quick Billing System

---

## 1. Assigned Files

### `src/model/` (Object-Oriented Programming & Comparators)
- `User.java` — Abstract base class (`abstract class User`, `abstract String getRole()`, `displayWelcome()`)
- `Customer.java` — Subclass of `User` implementing `Discountable`; static constant `LOYALTY_RATE`
- `Admin.java` — Subclass of `User` with admin role & welcome behavior
- `Product.java` — Encapsulated product model implementing `Comparable<Product>` (natural ordering by name)
- `CartItem.java` — Line item pairing `Product` and quantity
- `Order.java` — Order entity implementing `Reportable` (`generateSummary()`)
- `Discountable.java` — Interface for applying discounts
- `Reportable.java` — Interface for generating summary reports
- `PriceComparator.java` — `Comparator<Product>` for sorting products by price
- `OrderAmountComparator.java` — `Comparator<Order>` for `PriorityQueue` (highest bill first)

### `src/thread/` (Multithreading & Concurrency)
- `BillPrintTask.java` — `Thread` subclass that formats the receipt concurrently
- `OrderSaveTask.java` — `Runnable` implementation that saves the order to `DataStore`
- `CheckoutWorker.java` — `Thread` subclass used to simulate concurrent last-unit checkout
- `ConcurrentCheckoutSimulator.java` — Demonstrates `NEW` → `RUNNABLE` → `TERMINATED` states, `start()`, `join()`, `interrupt()`, and priorities (`MAX_PRIORITY`, `NORM_PRIORITY`, `MIN_PRIORITY`)
- `InventoryWatchdog.java` — Daemon `Thread` (`setDaemon(true)`) that periodically monitors stock using `sleep()` and exits cleanly on `interrupt()`

### Synchronization Support
- `src/service/InventoryService.java` — `synchronized` blocks on `this` (`deductStock`) and `store.getInventoryLock()` (`tryDeductOne`)
- `src/utility/AppLog.java` — Thread-safe `StringBuffer` logger with `synchronized` `info()` method

---

## 2. Syllabus Topics Covered

| Unit | Topic | Where in Your Code |
|------|-------|--------------------|
| **Unit 1: OOP** | Classes, Objects, Constructors, `this` | `User`, `Customer`, `Admin`, `Product`, `CartItem`, `Order` |
| **Unit 1: OOP** | `static` variables & methods | `Customer.LOYALTY_RATE` |
| **Unit 1: OOP** | Encapsulation | `private` fields with getters/setters across all models |
| **Unit 1: OOP** | Inheritance & Abstract Class | `Customer` and `Admin` extend `abstract class User` |
| **Unit 1: OOP** | Interfaces | `Discountable`, `Reportable` |
| **Unit 1: OOP** | Method Overriding & Runtime Polymorphism | `getRole()`, `displayWelcome()`, `applyDiscount()` on `User` references |
| **Unit 4: Collections** | `Comparable` & `Comparator` | `Product.compareTo`, `PriceComparator`, `OrderAmountComparator` |
| **Unit 5: Multithreading** | `Thread` subclass vs `Runnable` | `BillPrintTask`, `CheckoutWorker`, `InventoryWatchdog` vs `OrderSaveTask` |
| **Unit 5: Multithreading** | `start()`, `run()`, `sleep()`, `join()`, `interrupt()` | `ConcurrentCheckoutSimulator`, `InventoryWatchdog` |
| **Unit 5: Multithreading** | Daemon thread, Priority, Lifecycle States | `InventoryWatchdog.setDaemon(true)`, `getState()`, `MAX/NORM/MIN_PRIORITY` |
| **Unit 5: Concurrency** | Race condition, Critical section, Intrinsic locks, `volatile` | `InventoryService.deductStock` / `tryDeductOne`, `AppLog.info`, worker flags |

---

## 3. Viva Talking Points

1. **Why is `User` abstract?** Every account is either a `Customer` or an `Admin`; `User` holds shared fields (`userId`, `username`, `password`, `fullName`) and forces subclasses to implement `getRole()`.
2. **How does `ConcurrentCheckoutSimulator` prevent overselling?** Two `CheckoutWorker` threads race for 1 remaining unit, but `InventoryService.tryDeductOne()` uses `synchronized (store.getInventoryLock())` so only one thread can read-check-decrement stock at a time.
3. **Why `StringBuffer` in `AppLog`?** `StringBuffer` is synchronized (thread-safe), and making `AppLog.info()` `synchronized` ensures a full `[ThreadName] message` line is appended atomically without interleaving.
