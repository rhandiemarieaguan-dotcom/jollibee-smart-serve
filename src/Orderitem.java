package smartserve;

public class OrderItem {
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
