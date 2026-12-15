# Member 3 — Custom Exceptions, Order/Checkout Flow & Console Entry (Units 3 & 4 Queues)

**Course:** Programming in Java (`25CSE0202`)  
**Project:** SCANqwik – Smart Shopping and Quick Billing System

---

## 1. Assigned Files

### `src/exceptions/` (Custom Checked & Unchecked Exceptions)
- `ProductNotFoundException.java` — Checked exception when a product ID/name is not found
- `InsufficientStockException.java` — Checked exception when requested quantity exceeds stock
- `InvalidLoginException.java` — Checked exception for invalid credentials or role mismatch
- `EmptyCartException.java` — Checked exception when viewing/editing/checking out an empty cart
- `CheckoutException.java` — Checked exception when checkout threads are interrupted or order save fails
- `InvalidInputException.java` — Unchecked (`RuntimeException`) for invalid console input

### `src/service/` (Order Processing & Queues)
- `OrderService.java` — Coordinates checkout, generates static order IDs (`generateOrderId()`), launches `OrderSaveTask` and `BillPrintTask`, joins threads, and maintains:
  - `Queue<Order>` (`LinkedList`) for orders being processed
  - `PriorityQueue<Order>` (`OrderAmountComparator`) for highest-value bills
  - `Deque<Order>` (`ArrayDeque`) for the last 5 completed orders

### `src/main/` (Console Entry & Exception Handling)
- `Main.java` — Console menus, Customer Dashboard, Admin Dashboard, `try-catch`, multiple `catch` blocks, `finally` block in `Main.run()` (`stopWatchdog(); scanner.close();`), and exception propagation

---

## 2. Syllabus Topics Covered

| Unit | Topic | Where in Your Code |
|------|-------|--------------------|
| **Unit 3: Exceptions** | Checked vs Unchecked Exceptions | 5 checked `Exception` subclasses vs `InvalidInputException` (`RuntimeException`) |
| **Unit 3: Exceptions** | `try-catch` & Multiple `catch` Blocks | `Main.run()`, `customerDashboard()`, `adminDashboard()` |
| **Unit 3: Exceptions** | `finally` Block | `Main.run()` wraps the main menu loop in `try { ... } finally { stopWatchdog(); scanner.close(); }` |
| **Unit 3: Exceptions** | `throw` and `throws` Keywords | `OrderService.checkout()`, `AuthService.login()`, `Main` helper methods |
| **Unit 3: Exceptions** | Exception Propagation | `AuthService.loginAsAdmin()` does not catch `InvalidLoginException` — it propagates to `Main.adminLogin()` |
| **Unit 3: Exceptions** | Input Validation | `Main` calling `InputValidator` and throwing `InvalidInputException` |
| **Unit 4: Collections** | `Queue`, `Deque`, `PriorityQueue` | `processingQueue`, `recentOrders` (`ArrayDeque`), `highValueOrders` (`PriorityQueue`) in `OrderService` |

---

## 3. Viva Talking Points

1. **Difference between checked and unchecked exceptions in this project?** Business/domain failures (`ProductNotFoundException`, `InsufficientStockException`, `EmptyCartException`, `InvalidLoginException`, `CheckoutException`) extend `Exception` so callers must handle or declare them. Input format errors (`InvalidInputException`) extend `RuntimeException` and are caught centrally in `Main`.
2. **How does `finally` work in `Main.run()`?** Whether the user exits normally via option `4` or an unexpected error occurs, `finally` guarantees `stopWatchdog()` interrupts the daemon thread and `scanner.close()` releases console input.
3. **Why three queue types in `OrderService`?** `Queue` (`LinkedList`) processes orders FIFO, `PriorityQueue` surfaces the highest-value order first using `OrderAmountComparator`, and `Deque` (`ArrayDeque`) keeps a sliding window of the 5 most recent orders.
