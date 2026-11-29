package smartserve;

public class MenuItem {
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
