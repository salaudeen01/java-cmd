package assessment;

public class BorrowedItem {
    private final int itemId;
    private final String itemName;
    private final int quantity;
    private final Category category;

    public BorrowedItem(int equipmentId, String equipmentName, Category category, int quantity) {
        if(equipmentId <= 0 || equipmentName == null || equipmentName.isBlank() || quantity <= 0 || category == null) {
            throw new IllegalArgumentException("Valid equipment details and positive quantity are required.");
        }
        this.itemId = equipmentId;
        this.itemName = equipmentName;
        this.quantity = quantity;
        this.category = category;
    }

    public int getEquipmentId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    public Category getCategory() {
        return category;
    }
}
