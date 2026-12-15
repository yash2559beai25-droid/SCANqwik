# SCANqwik – Project Documentation (25CSE0202)

## 1. Problem statement

Shoppers wait in billing queues while a cashier looks up each item.
SCANqwik is a **console** Smart Shopping system: type a product ID, fill a cart,
print a bill. Catalog, users and orders are stored **in memory** using Java
collections (no database — that is outside this course).

## 2. Objectives and scope

- Customer register/login and admin login  
- Product list, search, scan-by-ID, admin CRUD  
- Cart with stock checks, checkout, unique order ID, formatted bill  
- Order history and simple sales totals  
- Demonstrate OOP, arrays/strings/wrappers, exceptions, collections, threads  

**Limitation:** data is lost when the program exits.

## 3. Design

See `docs/ARCHITECTURE.md` and `docs/SYLLABUS_MAPPING.md`.

Sample bill:

```
========================================
              SCANqwik BILL
========================================
Order ID : SQ-20261125012200-4821
ITEM               QTY    PRICE   AMOUNT
Maggi Noodles        2    14.00    28.00
TOTAL                          ...
```

## 4. Test cases

| # | Scenario | Expected |
|---|----------|----------|
| T1 | Invalid email on register | Error, no user created |
| T2 | Duplicate username | InvalidLoginException |
| T3 | Wrong password | InvalidLoginException |
| T4 | Admin used on customer login | Rejected |
| T5 | Unknown product ID | ProductNotFoundException |
| T6 | Qty > stock | InsufficientStockException |
| T7 | Checkout empty cart | EmptyCartException |
| T8 | Successful checkout | Bill printed, stock reduced, history shows order |
| T9 | Restart program | Seed catalog is back; previous orders gone |
| T10 | Concurrent demo, stock 1 | Only one thread SOLD |

## 5. Viva – short answers

**Why no database?** Course 25CSE0202 stops at multithreading. Persistence is collections in `DataStore`.

**Abstract User?** Nobody is a generic user. Customer and Admin must implement `getRole()`.

**Overload vs override?** Overload: three search methods. Override: `applyDiscount` in Customer (2%).

**StringBuilder vs StringBuffer?** Bill is one thread → StringBuilder. AppLog is many threads → StringBuffer.

**Why intern barcodes?** Same ID text shares the string pool; `sameBarcode` can use `==` after intern.

**Why synchronized inventory?** Two checkouts could both read stock=1. The lock is the critical section.

**Daemon watchdog?** Background stock watcher. `setDaemon(true)` so it does not keep the JVM alive after Exit.

**join()?** Main waits until save and bill threads finish before printing the receipt.
