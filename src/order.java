package smartserve;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Order {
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
