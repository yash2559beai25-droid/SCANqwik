# Member 2 — DataStore, Catalog/Cart Services, Strings & Wrappers (Units 2 & 4)

**Course:** Programming in Java (`25CSE0202`)  
**Project:** SCANqwik – Smart Shopping and Quick Billing System

---

## 1. Assigned Files

### `src/store/` (In-Memory Store)
- `DataStore.java` — Singleton in-memory store (`getInstance()`, no SQL/JDBC) holding users, products, and orders with `synchronized` accessors

### `src/service/` (Auth, Catalog & Cart Services)
- `AuthService.java` — Customer registration, login validation, and `loginAsAdmin`
- `ProductService.java` — Product CRUD, catalog iteration (`Iterator`), sorting (`Collections.sort`), and overloaded search (`searchById`, `searchByName`, `search(query, mode)`)
- `CartService.java` — Cart management using `LinkedHashMap`, `LinkedList`, and `ListIterator` (forward subtotal & backward newest-first listing)

### `src/utility/` (Arrays, Strings, Wrappers & UI Helpers)
- `InputValidator.java` — Static input validation using `Integer`, `Double`, `Boolean`, `Character`, and autoboxing/unboxing
- `StringTools.java` — Barcode normalization (`trim()`, `intern()`), String pool comparison (`==` vs `equals`), `indexOf` search, `substring`, `String.format`
- `BillGenerator.java` — Builds receipt table using a 2D array (`String[][]`) and `StringBuilder`
- `ConsoleUI.java` — Console banners and formatting helpers

---

## 2. Syllabus Topics Covered

| Unit | Topic | Where in Your Code |
|------|-------|--------------------|
| **Unit 1: OOP** | Static singleton & method overloading | `DataStore.getInstance()`, `ProductService.search*` |
| **Unit 2: Arrays** | 2D Arrays | `BillGenerator.generate()` (`String[][] table`) |
| **Unit 2: Strings** | Immutability & String Pool | `StringTools.normalizeBarcode()` (`trim()`, `intern()`), `sameBarcode()` |
| **Unit 2: Strings** | Comparison, Searching, Manipulation, Formatting | `equals`, `equalsIgnoreCase`, `indexOf`, `substring`, `toUpperCase`, `String.format` |
| **Unit 2: Strings** | `StringBuilder` | `BillGenerator.generate()` |
| **Unit 2: Wrappers** | `Integer`, `Double`, `Boolean`, `Character` + Autoboxing/Unboxing | `InputValidator` (`valueOf`, `intValue`, `doubleValue`, `charValue`, `Boolean.TRUE/FALSE`) |
| **Unit 4: Collections** | `ArrayList` & `LinkedList` | `ProductService`, `CartService`, `DataStore` |
| **Unit 4: Collections** | `HashSet`, `LinkedHashSet`, `TreeSet` | Unique product IDs, recently scanned IDs (insertion order), sorted categories |
| **Unit 4: Collections** | `HashMap`, `LinkedHashMap`, `TreeMap` | Users by username, catalog/cart in insertion order, catalog sorted by ID |
| **Unit 4: Collections** | `Iterator`, `ListIterator`, `Collections.sort` | `ProductService` (`Iterator`, `Collections.sort`), `CartService` (`ListIterator`) |

---

## 3. Viva Talking Points

1. **Why use `String[][]` and `StringBuilder` in `BillGenerator`?** The 2D array holds structured `[name, qty, price, amount]` rows, and `StringBuilder` avoids creating temporary `String` objects inside loops since `String` is immutable.
2. **Why `intern()` in `StringTools`?** `intern()` places normalized barcodes in the String pool so identical barcodes share the same reference (`==`), while `equals()` still checks character content.
3. **Why different `Map` and `Set` implementations?** `HashMap`/`HashSet` give fast `O(1)` lookup, `LinkedHashMap`/`LinkedHashSet` preserve scan/insertion order, and `TreeMap`/`TreeSet` keep keys/categories sorted automatically.
