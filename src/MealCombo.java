package smartserve;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MealCombo {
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
