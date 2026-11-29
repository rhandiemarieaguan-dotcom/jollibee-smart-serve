package smartserve;

public class DineInOrder extends Order {
    private int tableNumber;

    public DineInOrder(int orderId) {
        super(orderId);
    }

    public int getTableNumber() { return tableNumber; }

    public void assignTable(int tableNumber) {
        this.tableNumber = tableNumber;
    }
}
