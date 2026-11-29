package smartserve;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DigitalMenu {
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
