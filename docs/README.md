# Jollibee SmartServe

IT211 – Section 2-2 team project. A Java program for taking and managing Jollibee orders and reservations. It has a console version and an optional Swing window (GUI). Customers can view the menu, place Dine-In, Takeout or Delivery orders, pay, track an order and reserve a table. Staff can log in with a PIN to manage orders, the kitchen queue, reservations and the menu.

## Members and the Classes They Wrote

| Member | Classes |
|---|---|
| **Aldred C. Valdez** (AC) | `Cart`, `MenuItem`, `Reservation` (core classes, task 2.01) |
| **Tresia May Grantos** (TM) | `Validator`, `StaffLogin` (validation, task 2.02) |
| **Aloha Jil Gozarin** (AJ) | `PricedItem`, `OrderLine`, `Order`, `DineInOrder`, `TakeoutOrder` (base class and subclasses, tasks 3.01–3.03) |
| **Elaysa Golde** (EG) | `PaymentMethod`, `ExactPayment`, `CashPayment`, `DebitCardPayment`, `CreditCardPayment`, `EWalletPayment`, `GiftCardPayment`, `Payments`, `DeliveryOrder`, `Store`, `SmartServeApp` (interfaces, rules, queue, integration, tasks 4.01–4.05 and 5.01) |
| **Manilyn Glodo** (MG) | `Main`, `CustomerConsole`, `Input`, `SmartServeGUI` (console menu and Swing front end, tasks 2.03 and 6.07) |
| **Rhandie Marie Guan** (RM) | `StaffConsole` (staff view and error handling, tasks 5.02–5.03) |
| **Danielle Gealone** (DG) | `Check`, `AllTests` and all `*Test.java` files (tests, tasks 2.05, 5.04 and 6.03) |

## How to Run (on a fresh computer)

1. Install the **Java JDK 17 or newer** (it must include `javac`). Check with `java -version` and `javac -version`.
2. Extract the project ZIP. All `.java` files are in one folder (default package).
3. Open a terminal inside that folder.
4. Compile everything:

   ```
   javac *.java
   ```

5. Run the program:

   | What | Command |
   |---|---|
   | Console version | `java Main` |
   | Swing window (needs a desktop with a display) | `java SmartServeGUI` |
   | Automated tests | `java AllTests` |

**Staff PIN:** `1234`. Data is kept in memory only, so it resets every time the program closes.
