# SCANqwik – Smart Shopping and Quick Billing System

Console-based Core Java + JDBC project (Programming in Java – 25CSE0202).
Customers type a product ID, add items to a cart, and print a bill.

**MySQL 8.0 + JDBC persistence** (with automatic in-memory fallback if MySQL is offline).
Configure your MySQL credentials in `db.properties` (defaults: `root` / `root`, database `scanqwik`).
The schema is auto-created on startup (and also available in `sql/schema.sql`).

## Run in IntelliJ IDEA

1. Install **JDK 8+**.
2. **File → Open** this folder.
3. Mark `src` as Sources Root if IntelliJ did not.
4. Run `main.Main`.

Default admin: **admin** / **admin123**  
Sample barcodes: `8901001` … `8901010`

From a terminal at the project root:

```
compile.bat
run.bat
```

Data is reset every time you start the program (in-memory store).

## Packages

| Package | Role |
|---------|------|
| `main` | Console menus |
| `model` | User, Customer, Admin, Product, Cart, Order |
| `store` | Shared in-memory data (`DataStore`) |
| `service` | Auth, products, cart, inventory, orders |
| `exceptions` | Custom checked/unchecked exceptions |
| `utility` | Validation, strings, bill, log |
| `thread` | Checkout workers, daemon watchdog |

Syllabus map: `docs/SYLLABUS_MAPPING.md`
