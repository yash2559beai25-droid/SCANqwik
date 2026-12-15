# 25CSE0202 – Where each topic lives in SCANqwik

Open these files in the viva. Includes Core Java + MySQL JDBC persistence.

## 1. Object-Oriented Programming

| Topic | File / how it is used |
|-------|------------------------|
| Classes and objects | Every class; `new Customer(...)`, `new Product(...)` |
| Methods and constructors | Models + services |
| `this` keyword | Model constructors (`User`, `Product`, …) |
| Static variables and methods | `DataStore.getInstance()`, `InputValidator`, `OrderService.generateOrderId()`, `Customer.LOYALTY_RATE` |
| Encapsulation | private fields + getters/setters |
| Inheritance | `Customer` / `Admin` extend `User` |
| Polymorphism / runtime | `User user = authService.login(...)` then `user.displayWelcome()`, `user.applyDiscount()` |
| Method overloading | `ProductService.searchById` / `searchByName` / `search(query, mode)` |
| Method overriding | `getRole()`, `displayWelcome()`, `applyDiscount()` |
| Abstraction / abstract class | `abstract class User` |
| Interfaces | `Discountable`, `Reportable` |
| Object modelling | this file + `docs/ARCHITECTURE.md` |

## 2. Arrays, Strings, Wrappers

| Topic | File / how it is used |
|-------|------------------------|
| 2D arrays | `BillGenerator` – `String[][] table` of bill lines |
| String immutability | `StringTools.normalizeBarcode` – `trim()` returns a new String |
| String pool | `intern()` on barcodes; `==` after intern in `sameBarcode` |
| String comparison | `equals`, `equalsIgnoreCase`, intern `==` |
| String searching | `indexOf` in `StringTools.nameContains` |
| String manipulation | `substring`, `toUpperCase`, `trim`, `displayName` |
| String formatting | `String.format` / `StringTools.money` |
| StringBuilder | `BillGenerator` receipt |
| StringBuffer | `AppLog` (thread-safe log) |
| Integer, Double, Boolean, Character | `InputValidator` |
| Autoboxing / unboxing | `Integer value = Integer.valueOf(...)` then `int unboxed = value` |

## 3. Exception Handling

| Topic | File / how it is used |
|-------|------------------------|
| Checked vs unchecked | Checked: `ProductNotFoundException`, `InsufficientStockException`, `InvalidLoginException`, `EmptyCartException`, `CheckoutException`. Unchecked: `InvalidInputException` |
| try-catch, multiple catch | `Main` dashboards |
| `finally` | `Main.run()` wraps the main loop in `try { ... } finally { stopWatchdog(); scanner.close(); }` |
| throw / throws | `AuthService.login` throws `InvalidLoginException`; `throw new ...` |
| Propagation | `loginAsAdmin` calls `login` and does not catch – exception goes to `Main` |
| Custom exceptions | `src/exceptions/` |
| Input validation | `InputValidator` + service checks |
| Test cases | `docs/PROJECT_DOCUMENTATION.md` |

## 4. Collections Framework

| Topic | File / how it is used |
|-------|------------------------|
| ArrayList | product lists, bill item copies, all orders |
| LinkedList | cart lines; per-user order history |
| HashSet | unique product IDs |
| LinkedHashSet | recently scanned IDs (insertion order) |
| TreeSet | product categories sorted |
| HashMap | users by username |
| LinkedHashMap | product catalog and cart-by-ID (scan order) |
| TreeMap | catalog sorted by ID |
| Queue | checkout processing queue (`LinkedList`) |
| Deque | last 5 completed orders (`ArrayDeque`) |
| PriorityQueue | highest bill first (`OrderAmountComparator`) |
| Iterator | catalog walk in `ProductService` |
| ListIterator | cart subtotal (forward) and newest-first (backward) |
| Comparable | `Product.compareTo` by name |
| Comparator | `PriceComparator`, `OrderAmountComparator` |
| Collections utility | `Collections.sort` |

## 5. Multithreading

| Topic | File / how it is used |
|-------|------------------------|
| Process vs thread / concurrent | two checkout workers + bill/save together |
| `Thread` subclass | `BillPrintTask`, `CheckoutWorker`, `InventoryWatchdog` |
| `Runnable` | `OrderSaveTask` |
| `start()` / `run()` | checkout and demo |
| `sleep()` | workers and watchdog |
| Lifecycle / states | demo prints `getState()` NEW / RUNNABLE / TERMINATED |
| `join()` | wait for save + bill; wait for demo workers |
| `interrupt()` | exit watchdog; cancel Checkout-C |
| Daemon thread | `InventoryWatchdog.setDaemon(true)` |
| Thread priority | save thread, watchdog MIN, demo MAX vs NORM |
| Race / critical section | two threads, last unit of stock |
| synchronized method/block | `InventoryService.deductStock` / `tryDeductOne` |
| Intrinsic lock | `synchronized (this)` and `synchronized (store.getInventoryLock())` |
| Atomicity / visibility | stock write only inside lock; `volatile` flags on workers |

## 6. JDBC and Database Programming (Lectures 17–20)

| Topic | File / how it is used |
|-------|------------------------|
| Relational / SQL concepts | `sql/schema.sql` (`users`, `products`, `orders`, `order_items`, PK/FK constraints) |
| JDBC architecture, drivers, URL, `DriverManager`, `Connection` | `db/DBConnection.java` + `db.properties` + `lib/mysql-connector-j-8.4.0.jar` |
| `Statement` (`executeQuery`, `executeUpdate`) | `db/DBInitializer.java` (DDL schema creation & `SELECT COUNT(*)`) |
| `PreparedStatement` & parameter binding | `dao/UserDAO.java`, `dao/ProductDAO.java`, `dao/OrderDAO.java` (`?` placeholders, `setString`/`setInt`/`setDouble`/`setTimestamp`) |
| Resource management | `try-with-resources` closing `Connection`, `Statement`/`PreparedStatement`, `ResultSet` |
| CRUD & `ResultSet` processing | `ProductDAO` (`insert`, `findById`, `findAll`, `update`, `updateStock`, `deleteById`), `UserDAO`, `OrderDAO`; `while (rs.next())`, typed getters, `mapRow(ResultSet)` |
| JDBC Transactions | `OrderDAO.insertOrder` (`setAutoCommit(false)`, `commit()`, `rollback()`) |
