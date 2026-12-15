# SCANqwik Architecture (Core Java only)

## Storage

`store.DataStore` is a **singleton**. It holds:

- users in a `HashMap` (username → User)
- products in a `LinkedHashMap` (product ID → Product)
- orders in an `ArrayList` plus per-user `LinkedList`

There is **no database**. Closing the program clears the data.

## Module flow

```
Main (Scanner menus)
  ├── AuthService  → DataStore users
  ├── ProductService → DataStore products + TreeSet categories
  ├── CartService → LinkedList + LinkedHashMap
  ├── InventoryService (synchronized stock)
  └── OrderService → DataStore orders
        ├── OrderSaveTask (Runnable)
        └── BillPrintTask (extends Thread)
```

InventoryWatchdog is a **daemon** thread started with the app.

## Class diagram (draw this for the report)

```
Discountable <<interface>>
Reportable   <<interface>>

User {abstract} implements Discountable
    Customer
    Admin

Product implements Comparable, Reportable
CartItem --> Product
Order implements Reportable
    Order --> CartItem

DataStore (singleton)
AuthService / ProductService / CartService / InventoryService / OrderService
Main
```
