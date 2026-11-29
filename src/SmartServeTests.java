
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public class SmartServeTests {

    static int passed = 0;
    static int failed = 0;

    // Check if a test passes or fails
    static void check(String name, boolean condition) {
        if (condition) {
            System.out.println("PASS: " + name);
            passed++;
        } else {
            System.out.println("FAIL: " + name);
            failed++;
        }
    }

    // Test whether invalid input throws an exception
    static void expectException(
            String name,
            Class<? extends Throwable> type,
            Runnable action) {

        try {
            action.run();
            check(name, false);
        } catch (Throwable e) {
            check(name, type.isInstance(e));
        }
    }

    public static void main(String[] args) {

        MenuItem burger = new MenuItem(
            1, "Yumburger", "Burger", 45.0, true
        );

        MenuItem fries = new MenuItem(
            2, "Fries", "Sides", 40.0, true
        );

        // MENU ITEM TESTS
        check("MenuItem name",
            burger.getName().equals("Yumburger"));

        check("MenuItem price",
            burger.getPrice() == 45.0);

        burger.setAvailable(false);

        check("MenuItem availability",
            !burger.isAvailable());

        // DIGITAL MENU TESTS
        DigitalMenu menu = new DigitalMenu(
            1, Arrays.asList(burger, fries)
        );

        check("DigitalMenu item count",
            menu.displayItems().size() == 2);

        check("DigitalMenu find item",
            menu.findItem(2) == fries);

        check("DigitalMenu unknown item",
            menu.findItem(99) == null);

        expectException(
            "DigitalMenu rejects empty list",
            IllegalArgumentException.class,
            () -> new DigitalMenu(2, List.of())
        );

        // MEAL COMBO TESTS
        MealCombo combo = new MealCombo(
            1, "Snack Combo", 75.0,
            Arrays.asList(burger, fries)
        );

        check("MealCombo components",
            combo.getComponents().size() == 2);

        expectException(
            "MealCombo rejects one item",
            IllegalArgumentException.class,
            () -> new MealCombo(
                2, "Solo", 50.0, List.of(burger)
            )
        );

        // ORDER ITEM TESTS
        OrderItem item = new OrderItem(burger, 2);

        check("OrderItem subtotal",
            item.getSubtotal() == 90.0);

        item.changeQuantity(3);

        check("OrderItem quantity update",
            item.getSubtotal() == 135.0);

        expectException(
            "OrderItem rejects zero quantity",
            IllegalArgumentException.class,
            () -> new OrderItem(burger, 0)
        );

        // DINE-IN ORDER TESTS
        DineInOrder dine = new DineInOrder(101);

        dine.assignTable(5);
        dine.addItem(burger, 2);

        check("DineInOrder table number",
            dine.getTableNumber() == 5);

        check("Order total",
            dine.getTotalAmount() == 90.0);

        dine.confirmOrder();

        dine.updateStatus(OrderStatus.PREPARING);

        check("Order status update",
            dine.getStatus() == OrderStatus.PREPARING);

        expectException(
            "Order rejects empty confirmation",
            IllegalStateException.class,
            () -> new DineInOrder(103).confirmOrder()
        );

        // TAKEOUT ORDER TESTS
        TakeoutOrder takeout = new TakeoutOrder(102);

        check("Takeout order number",
            takeout.getOrderNumber().equals("TO-0102"));

        takeout.addItem(fries, 1);

        check("Takeout order total",
            takeout.calculateTotal() == 40.0);

        // PAYMENT TESTS
        Payment payment = new Payment(
            1, PaymentMethod.CASH, 90.0, 100.0
        );

        check("Payment change",
            payment.getChange() == 10.0);

        expectException(
            "Payment rejects insufficient cash",
            IllegalStateException.class,
            () -> new Payment(
                2, PaymentMethod.CASH, 90.0, 50.0
            ).recordPayment()
        );

        // QR CODE TESTS
        QRCodeAccess qr = new QRCodeAccess(
            "https://smartserve.example/menu"
        );

        check("QRCodeAccess generates QR",
            qr.generateQR().contains(qr.getWebsiteLink()));

        // CUSTOMER TESTS
        Customer customer = new Customer(
            1, "Ana", "09171234567"
        );

        check("Customer profile",
            customer.getName().equals("Ana"));

        check("Customer views menu",
            customer.viewMenu(menu).size() == 2);

        // RESERVATION TESTS
        LocalDateTime pickup =
            LocalDateTime.now().plusDays(1);

        Reservation reservation = new Reservation(
            "R-001", pickup, "09171234567"
        );

        reservation.convertToOrder(takeout);

        check("Reservation converts to order",
            reservation.getOrder() == takeout);

        reservation.cancelReservation();

        check("Reservation cancellation",
            reservation.getStatus().equals("Cancelled"));

        // EMPLOYEE TESTS
        Employee employee = new Employee(
            1, "Ana", "Cashier"
        );

        check("Employee creates dine-in order",
            employee.createDineInOrder(201)
                instanceof DineInOrder);

        check("Employee creates takeout order",
            employee.createTakeoutOrder(202)
                instanceof TakeoutOrder);

        // DISPLAY FINAL RESULTS
        System.out.println("\n========================");
        System.out.println("Tests passed: " + passed);
        System.out.println("Tests failed: " + failed);
        System.out.println("========================");

        if (failed > 0) {
            System.exit(1);
        }
    }
}

