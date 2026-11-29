package smartserve;

public class TakeoutOrder extends Order {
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
