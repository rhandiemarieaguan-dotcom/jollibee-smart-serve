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
            dineIn.assignTable(askInt("Table number: "));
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
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid quantity.");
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
            Payment payment = new Payment(1, PaymentMethod.CASH, order.getTotalAmount(), tendered);
            try {
                cashier.processPayment(order, payment);
                return;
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
        System.out.printf("Total:  %.2f%n", order.getTotalAmount());
        System.out.printf("Cash:   %.2f%n", order.getPayment().getAmountTendered());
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
        this.websiteLink = websiteLink;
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
        this.itemId = itemId;
        this.name = name;
        this.category = category;
        this.price = price;
        this.isAvailable = isAvailable;
    }

    public int getItemId() { return itemId; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return isAvailable; }

    // State changes go through methods, not public fields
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
        this.comboId = comboId;
        this.comboName = comboName;
        this.comboPrice = comboPrice;
        this.components = new ArrayList<>(components);
    }

    public int getComboId() { return comboId; }
    public String getComboName() { return comboName; }
    public double getComboPrice() { return comboPrice; }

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
        this.menuId = menuId;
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
        if (quantity < 1) throw new IllegalArgumentException("Quantity must be at least 1.");
        this.menuItem = menuItem;
        this.quantity = quantity;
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
        if (qty < 1) throw new IllegalArgumentException("Quantity must be at least 1.");
        this.quantity = qty;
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
        this.paymentId = paymentId;
        this.method = method;
        this.amountDue = amountDue;
        this.amountTendered = amountTendered;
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
        this.orderId = orderId;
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

    public void addItem(MenuItem item, int qty) {
        items.add(new OrderItem(item, qty));
        calculateTotal();
    }

    public void removeItem(MenuItem item) {
        items.removeIf(oi -> oi.getMenuItem().getItemId() == item.getItemId());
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

    public void updateStatus(OrderStatus newStatus) {
        this.status = newStatus;
    }

    public void attachPayment(Payment payment) {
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
        this.tableNumber = tableNumber;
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
        this.customerId = customerId;
        this.name = name;
        this.contactNumber = contactNumber;
    }

    public int getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getContactNumber() { return contactNumber; }

    public void scanQRCode(QRCodeAccess qr) {
        System.out.println(name + " scanned " + qr.getWebsiteLink());
    }

    public java.util.List<MenuItem> viewMenu(DigitalMenu menu) {
        return menu.displayItems();
    }

    public void placeOrder(Order order) {
        order.confirmOrder();
    }

    public Reservation reserveOrder(String reservationNumber, java.time.LocalDateTime pickupDateTime) {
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
        this.reservationNumber = reservationNumber;
        this.pickupDateTime = pickupDateTime;
        this.contactNumber = contactNumber;
        this.status = "Reserved";
    }

    public String getReservationNumber() { return reservationNumber; }
    public LocalDateTime getPickupDateTime() { return pickupDateTime; }
    public String getContactNumber() { return contactNumber; }
    public String getStatus() { return status; }
    public Order getOrder() { return order; }

    public void convertToOrder(Order order) {
        this.order = order;
        this.status = "Converted";
    }

    public void cancelReservation() { this.status = "Cancelled"; }

    public void sendReminder() {
        System.out.println("Reminder sent to " + contactNumber + " for " + reservationNumber);
    }

    public void notifyStaffIfLate() {
        if (LocalDateTime.now().isAfter(pickupDateTime)) {
            System.out.println("Staff notified: " + reservationNumber + " is late.");
        }
    }
}


class Employee {
    private int employeeId;
    private String name;
    private String role;

    public Employee(int employeeId, String name, String role) {
        this.employeeId = employeeId;
        this.name = name;
        this.role = role;
    }

    public int getEmployeeId() { return employeeId; }
    public String getName() { return name; }
    public String getRole() { return role; }

    public DineInOrder createDineInOrder(int orderId) { return new DineInOrder(orderId); }
    public TakeoutOrder createTakeoutOrder(int orderId) { return new TakeoutOrder(orderId); }

    public void updateOrderStatus(Order order, OrderStatus status) {
        order.updateStatus(status);
    }

    public void processPayment(Order order, Payment payment) {
        payment.recordPayment();
        order.attachPayment(payment);
    }

    public void manageReservation(Reservation reservation) {
        reservation.notifyStaffIfLate();
    }

    public void callCustomer(Reservation reservation) {
        System.out.println("Calling " + reservation.getContactNumber());
    }
}
