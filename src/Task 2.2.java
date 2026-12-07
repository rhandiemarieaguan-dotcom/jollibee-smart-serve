import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        new ConsoleMenu(buildMenu()).run();
    }

    private static DigitalMenu buildMenu() {
        List<MenuItem> items = new ArrayList<>();
        items.add(new MenuItem(1, "Yumburger", "Burger", 45.0, true));
        items.add(new MenuItem(2, "Jolly Spaghetti", "Pasta", 60.0, true));
        items.add(new MenuItem(3, "Fries", "Sides", 40.0, true));
        items.add(new MenuItem(4, "Iced Tea", "Drinks", 35.0, true));
        return new DigitalMenu(1, items);
    }
}

// Task 2.02: one place for the input rules. Every constructor, setter and
// state-changing method calls these, so nothing bypasses validation.
final class Validate {
    private Validate() {}

    static int positiveId(int value, String label) {
        if (value < 1) throw new IllegalArgumentException(label + " must be 1 or higher.");
        return value;
    }

    static String notBlank(String value, String label) {
        if (value == null || value.trim().isEmpty())
            throw new IllegalArgumentException(label + " must not be empty.");
        return value.trim();
    }

    static <T> T notNull(T value, String label) {
        if (value == null) throw new IllegalArgumentException(label + " must not be null.");
        return value;
    }

    static int quantity(int qty) {
        if (qty < 1) throw new IllegalArgumentException("Quantity must be at least 1.");
        return qty;
    }

    static double nonNegativeMoney(double value, String label) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0)
            throw new IllegalArgumentException(label + " must be 0 or more.");
        return value;
    }

    static double positiveMoney(double value, String label) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0)
            throw new IllegalArgumentException(label + " must be more than 0.");
        return value;
    }

    static String contactNumber(String value) {
        String v = notBlank(value, "Contact number");
        if (!v.matches("[0-9+\\-\\s]{7,15}"))
            throw new IllegalArgumentException("Contact number must have 7 to 15 digits.");
        return v;
    }

    static LocalDateTime futureDateTime(LocalDateTime value, String label) {
        notNull(value, label);
        if (!value.isAfter(LocalDateTime.now()))
            throw new IllegalArgumentException(label + " must be in the future.");
        return value;
    }
}

// Console flow: only asks questions and calls the classes. No business
// rules here.
class ConsoleMenu {
    private final Scanner in = new Scanner(System.in);
    private final DigitalMenu menu;
    private final Employee cashier = new Employee(1, "Ana", "Cashier");

    ConsoleMenu(DigitalMenu menu) {
        this.menu = menu;
    }

    void run() {
        System.out.println("=== Jollibee Smart Serve ===");
        showMenu();
        Order order = createOrder();
        takeItems(order);
        if (!confirm(order)) {
            System.out.println("Order cancelled.");
            return;
        }
        pay(order);
        cashier.updateOrderStatus(order, OrderStatus.PREPARING);
        printReceipt(order);
    }

    private void showMenu() {
        System.out.println("--- Menu ---");
        for (MenuItem item : menu.displayItems()) {
            System.out.printf("%d. %-16s %6.2f%n", item.getItemId(), item.getName(), item.getPrice());
        }
    }

    private Order createOrder() {
        int type = askInt("Order type (1 = Dine-in, 2 = Takeout): ");
        if (type == 1) {
            DineInOrder dineIn = cashier.createDineInOrder(1);
            while (true) {
                try {
                    dineIn.assignTable(askInt("Table number: "));
                    break;
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage());
                }
            }
            return dineIn;
        }
        return cashier.createTakeoutOrder(1);
    }

    private void takeItems(Order order) {
        while (true) {
            int id = askInt("Item no. (0 to finish): ");
            if (id == 0) {
                break;
            }
            MenuItem item = menu.findItem(id);
            if (item == null || !item.isAvailable()) {
                System.out.println("Item not available.");
                continue;
            }
            int qty = askInt("Quantity: ");
            try {
                order.addItem(item, qty);
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private boolean confirm(Order order) {
        if (order.getItems().isEmpty()) {
            System.out.println("No items ordered.");
            return false;
        }
        System.out.println("--- Review ---");
        for (OrderItem oi : order.reviewOrder()) {
            System.out.printf("%-16s x%d %8.2f%n", oi.getMenuItem().getName(), oi.getQuantity(), oi.getSubtotal());
        }
        System.out.printf("Total: %.2f%n", order.calculateTotal());
        String answer = askText("Confirm order? (y/n): ");
        if (!answer.equalsIgnoreCase("y")) {
            return false;
        }
        order.confirmOrder();
        return true;
    }

    private void pay(Order order) {
        while (true) {
            double tendered = askDouble("Cash tendered: ");
            try {
                Payment payment = new Payment(1, PaymentMethod.CASH, order.getTotalAmount(), tendered);
                cashier.processPayment(order, payment);
                return;
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            } catch (IllegalStateException e) {
                System.out.println("Not enough cash. Try again.");
            }
        }
    }

    private void printReceipt(Order order) {
        System.out.println("--- Receipt ---");
        if (order instanceof TakeoutOrder) {
            System.out.println("Order no: " + ((TakeoutOrder) order).getOrderNumber());
        } else if (order instanceof DineInOrder) {
            System.out.println("Table: " + ((DineInOrder) order).getTableNumber());
        }
        for (OrderItem oi : order.getItems()) {
            System.out.printf("%-16s x%d %8.2f%n", oi.getMenuItem().getName(), oi.getQuantity(), oi.getSubtotal());
        }
        System.out.printf("Total: %.2f%n", order.getTotalAmount());
        System.out.printf("Cash: %.2f%n", order.getPayment().getAmountTendered());
        System.out.printf("Change: %.2f%n", order.getPayment().getChange());
        System.out.println("Status: " + order.getStatus());
        System.out.println("Thank you!");
    }

    // ---- small input helpers ----
    private String askText(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {
            System.out.println("\nNo more input.");
            System.exit(0);
        }
        return in.nextLine().trim();
    }

    private int askInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(askText(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private double askDouble(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(askText(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}

enum OrderStatus {
    PENDING, PREPARING, READY, COMPLETED
}

enum PaymentMethod {
    CASH, DEBIT_CARD, CREDIT_CARD, E_WALLET
}

class QRCodeAccess {
    private String websiteLink;

    public QRCodeAccess(String websiteLink) {
        this.websiteLink = Validate.notBlank(websiteLink, "Website link");
    }

    public String getWebsiteLink() { return websiteLink; }

    public String generateQR() {
        return "QR[" + websiteLink + "]";
    }
}

class MenuItem {
    private int itemId;
    private String name;
    private String category;
    private double price;
    private boolean isAvailable;

    public MenuItem(int itemId, String name, String category, double price, boolean isAvailable) {
        this.itemId = Validate.positiveId(itemId, "Item ID");
        this.name = Validate.notBlank(name, "Item name");
        this.category = Validate.notBlank(category, "Category");
        this.price = Validate.positiveMoney(price, "Price");
        this.isAvailable = isAvailable;
    }

    public int getItemId() { return itemId; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return isAvailable; }

    // State changes go through methods, not public fields
    public void setName(String name) { this.name = Validate.notBlank(name, "Item name"); }
    public void setCategory(String category) { this.category = Validate.notBlank(category, "Category"); }
    public void setPrice(double price) { this.price = Validate.positiveMoney(price, "Price"); }
    public void setAvailable(boolean available) { this.isAvailable = available; }

    public boolean isOnMenu() { return isAvailable; }
}

class MealCombo {
    private int comboId;
    private String comboName;
    private double comboPrice;
    private List<MenuItem> components; // aggregation: 2..* MenuItem

    public MealCombo(int comboId, String comboName, double comboPrice, List<MenuItem> components) {
        if (components == null || components.size() < 2) {
            throw new IllegalArgumentException("A meal combo needs at least 2 menu items.");
        }
        if (components.contains(null)) {
            throw new IllegalArgumentException("A meal combo cannot contain a null menu item.");
        }
        this.comboId = Validate.positiveId(comboId, "Combo ID");
        this.comboName = Validate.notBlank(comboName, "Combo name");
        this.comboPrice = Validate.positiveMoney(comboPrice, "Combo price");
        this.components = new ArrayList<>(components);
    }

    public int getComboId() { return comboId; }
    public String getComboName() { return comboName; }
    public double getComboPrice() { return comboPrice; }

    public void setComboName(String comboName) { this.comboName = Validate.notBlank(comboName, "Combo name"); }
    public void setComboPrice(double comboPrice) { this.comboPrice = Validate.positiveMoney(comboPrice, "Combo price"); }

    public List<MenuItem> getComponents() {
        return Collections.unmodifiableList(components);
    }
}

class DigitalMenu {
    private int menuId;
    private LocalDateTime lastUpdated;
    private List<MenuItem> items; // aggregation: 1..* MenuItem

    public DigitalMenu(int menuId, List<MenuItem> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("A digital menu needs at least 1 menu item.");
        }
        if (items.contains(null)) {
            throw new IllegalArgumentException("A digital menu cannot contain a null menu item.");
        }
        this.menuId = Validate.positiveId(menuId, "Menu ID");
        this.items = new ArrayList<>(items);
        this.lastUpdated = LocalDateTime.now();
    }

    public int getMenuId() { return menuId; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }

    public List<MenuItem> displayItems() {
        return Collections.unmodifiableList(items);
    }

    public MenuItem findItem(int itemId) {
        for (MenuItem item : items) {
            if (item.getItemId() == itemId) return item;
        }
        return null;
    }
}

class OrderItem {
    private MenuItem menuItem; // refers to 1 MenuItem
    private int quantity;
    private double subtotal;

    public OrderItem(MenuItem menuItem, int quantity) {
        this.menuItem = Validate.notNull(menuItem, "Menu item");
        this.quantity = Validate.quantity(quantity);
        computeSubtotal();
    }

    public MenuItem getMenuItem() { return menuItem; }
    public int getQuantity() { return quantity; }
    public double getSubtotal() { return subtotal; }

    public double computeSubtotal() {
        subtotal = menuItem.getPrice() * quantity;
        return subtotal;
    }

    public void changeQuantity(int qty) {
        this.quantity = Validate.quantity(qty);
        computeSubtotal();
    }
}

class Payment {
    private int paymentId;
    private PaymentMethod method;
    private double amountDue;
    private double amountTendered;
    private double change;
    private LocalDateTime paymentDateTime;

    public Payment(int paymentId, PaymentMethod method, double amountDue, double amountTendered) {
        this.paymentId = Validate.positiveId(paymentId, "Payment ID");
        this.method = Validate.notNull(method, "Payment method");
        this.amountDue = Validate.nonNegativeMoney(amountDue, "Amount due");
        this.amountTendered = Validate.nonNegativeMoney(amountTendered, "Amount tendered");
        calculateChange();
    }

    public int getPaymentId() { return paymentId; }
    public PaymentMethod getMethod() { return method; }
    public double getAmountDue() { return amountDue; }
    public double getAmountTendered() { return amountTendered; }
    public double getChange() { return change; }
    public LocalDateTime getPaymentDateTime() { return paymentDateTime; }

    public double calculateChange() {
        change = Math.max(0, amountTendered - amountDue);
        return change;
    }

    public void recordPayment() {
        if (paymentDateTime != null) {
            throw new IllegalStateException("This payment was already recorded.");
        }
        if (amountTendered < amountDue) {
            throw new IllegalStateException("Amount tendered is less than amount due.");
        }
        this.paymentDateTime = LocalDateTime.now();
    }
}

abstract class Order {
    private int orderId;
    private LocalDateTime orderDateTime;
    private OrderStatus status;
    private double totalAmount;
    private List<OrderItem> items; // composition: 1..* OrderItem
    private Payment payment;       // 0..1 Payment

    protected Order(int orderId) {
        this.orderId = Validate.positiveId(orderId, "Order ID");
        this.orderDateTime = LocalDateTime.now();
        this.status = OrderStatus.PENDING;
        this.totalAmount = 0.0;
        this.items = new ArrayList<>();
    }

    public int getOrderId() { return orderId; }
    public LocalDateTime getOrderDateTime() { return orderDateTime; }
    public OrderStatus getStatus() { return status; }
    public double getTotalAmount() { return totalAmount; }
    public Payment getPayment() { return payment; }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    private void requirePending() {
        if (status != OrderStatus.PENDING || payment != null) {
            throw new IllegalStateException("Items can only be changed while the order is pending and unpaid.");
        }
    }

    public void addItem(MenuItem item, int qty) {
        Validate.notNull(item, "Menu item");
        if (!item.isAvailable()) {
            throw new IllegalArgumentException(item.getName() + " is not available.");
        }
        requirePending();
        items.add(new OrderItem(item, qty));
        calculateTotal();
    }

    public void removeItem(MenuItem item) {
        Validate.notNull(item, "Menu item");
        requirePending();
        boolean removed = items.removeIf(oi -> oi.getMenuItem().getItemId() == item.getItemId());
        if (!removed) {
            throw new IllegalArgumentException(item.getName() + " is not in this order.");
        }
        calculateTotal();
    }

    public List<OrderItem> reviewOrder() {
        return getItems();
    }

    public void confirmOrder() {
        if (items.isEmpty()) throw new IllegalStateException("Cannot confirm an empty order.");
        calculateTotal();
    }

    public double calculateTotal() {
        double total = 0;
        for (OrderItem oi : items) total += oi.computeSubtotal();
        this.totalAmount = total;
        return total;
    }

    // Status can only move forward one step: PENDING -> PREPARING -> READY -> COMPLETED
    public void updateStatus(OrderStatus newStatus) {
        Validate.notNull(newStatus, "Order status");
        if (newStatus.ordinal() != status.ordinal() + 1) {
            throw new IllegalStateException("Cannot change status from " + status + " to " + newStatus + ".");
        }
        this.status = newStatus;
    }

    public void attachPayment(Payment payment) {
        Validate.notNull(payment, "Payment");
        if (this.payment != null) {
            throw new IllegalStateException("This order is already paid.");
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot pay for an empty order.");
        }
        if (Math.abs(payment.getAmountDue() - totalAmount) > 0.005) {
            throw new IllegalArgumentException("Payment amount due does not match the order total.");
        }
        if (payment.getPaymentDateTime() == null) {
            throw new IllegalStateException("The payment has not been recorded yet.");
        }
        this.payment = payment;
    }
}

class DineInOrder extends Order {
    private int tableNumber;

    public DineInOrder(int orderId) {
        super(orderId);
    }

    public int getTableNumber() { return tableNumber; }

    public void assignTable(int tableNumber) {
        this.tableNumber = Validate.positiveId(tableNumber, "Table number");
    }
}

class TakeoutOrder extends Order {
    private String orderNumber;

    public TakeoutOrder(int orderId) {
        super(orderId);
        generateOrderNumber();
    }

    public String getOrderNumber() { return orderNumber; }

    public String generateOrderNumber() {
        this.orderNumber = "TO-" + String.format("%04d", getOrderId());
        return orderNumber;
    }
}

class Customer {
    private int customerId;
    private String name;
    private String contactNumber;

    public Customer(int customerId, String name, String contactNumber) {
        this.customerId = Validate.positiveId(customerId, "Customer ID");
        this.name = Validate.notBlank(name, "Customer name");
        this.contactNumber = Validate.contactNumber(contactNumber);
    }

    public int getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getContactNumber() { return contactNumber; }

    public void setName(String name) { this.name = Validate.notBlank(name, "Customer name"); }
    public void setContactNumber(String contactNumber) { this.contactNumber = Validate.contactNumber(contactNumber); }

    public void scanQRCode(QRCodeAccess qr) {
        Validate.notNull(qr, "QR code");
        System.out.println(name + " scanned " + qr.getWebsiteLink());
    }

    public List<MenuItem> viewMenu(DigitalMenu menu) {
        Validate.notNull(menu, "Menu");
        return menu.displayItems();
    }

    public void placeOrder(Order order) {
        Validate.notNull(order, "Order").confirmOrder();
    }

    public Reservation reserveOrder(String reservationNumber, LocalDateTime pickupDateTime) {
        return new Reservation(reservationNumber, pickupDateTime, contactNumber);
    }
}

class Reservation {
    private String reservationNumber;
    private LocalDateTime pickupDateTime;
    private String contactNumber;
    private String status;
    private Order order; // converted to 0..1 Order

    public Reservation(String reservationNumber, LocalDateTime pickupDateTime, String contactNumber) {
        this.reservationNumber = Validate.notBlank(reservationNumber, "Reservation number");
        this.pickupDateTime = Validate.futureDateTime(pickupDateTime, "Pickup date and time");
        this.contactNumber = Validate.contactNumber(contactNumber);
        this.status = "Reserved";
    }

    public String getReservationNumber() { return reservationNumber; }
    public LocalDateTime getPickupDateTime() { return pickupDateTime; }
    public String getContactNumber() { return contactNumber; }
    public String getStatus() { return status; }
    public Order getOrder() { return order; }

    private void requireReserved() {
        if (!"Reserved".equals(status)) {
            throw new IllegalStateException("Reservation is already " + status.toLowerCase() + ".");
        }
    }

    public void convertToOrder(Order order) {
        Validate.notNull(order, "Order");
        requireReserved();
        this.order = order;
        this.status = "Converted";
    }

    public void cancelReservation() {
        requireReserved();
        this.status = "Cancelled";
    }

    public void sendReminder() {
        requireReserved();
        System.out.println("Reminder sent to " + contactNumber + " for " + reservationNumber);
    }

    public void notifyStaffIfLate() {
        if ("Reserved".equals(status) && LocalDateTime.now().isAfter(pickupDateTime)) {
            System.out.println("Staff notified: " + reservationNumber + " is late.");
        }
    }
}

class Employee {
    private int employeeId;
    private String name;
    private String role;

    public Employee(int employeeId, String name, String role) {
        this.employeeId = Validate.positiveId(employeeId, "Employee ID");
        this.name = Validate.notBlank(name, "Employee name");
        this.role = Validate.notBlank(role, "Employee role");
    }

    public int getEmployeeId() { return employeeId; }
    public String getName() { return name; }
    public String getRole() { return role; }

    public void setName(String name) { this.name = Validate.notBlank(name, "Employee name"); }
    public void setRole(String role) { this.role = Validate.notBlank(role, "Employee role"); }

    public DineInOrder createDineInOrder(int orderId) { return new DineInOrder(orderId); }
    public TakeoutOrder createTakeoutOrder(int orderId) { return new TakeoutOrder(orderId); }

    public void updateOrderStatus(Order order, OrderStatus status) {
        Validate.notNull(order, "Order").updateStatus(status);
    }

    public void processPayment(Order order, Payment payment) {
        Validate.notNull(order, "Order");
        Validate.notNull(payment, "Payment");
        payment.recordPayment();
        order.attachPayment(payment);
    }

    public void manageReservation(Reservation reservation) {
        Validate.notNull(reservation, "Reservation").notifyStaffIfLate();
    }

    public void callCustomer(Reservation reservation) {
        System.out.println("Calling " + Validate.notNull(reservation, "Reservation").getContactNumber());
    }
}
