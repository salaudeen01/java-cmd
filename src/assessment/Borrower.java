package assessment;

import java.util.ArrayList;
import java.util.List;

import java.util.LinkedHashMap;
import java.util.Map;

public final class Borrower {
    private final String name;
    private final String email;
    private final Map<Integer, BorrowedItem> borrowedItems = new LinkedHashMap<>();

    public Borrower(String name, String email) {
        this.name = normalizeName(name);
        this.email = normalizeEmail(email);
    }

    public static String normalizeName(String name) {
        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        return name.trim();
    }

    public static String normalizeEmail(String email) {
        if(email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email cannot be empty.");
        }
        if(!email.contains("@")) {
            throw new IllegalArgumentException("Email must contain '@'.");
        }
        return email.trim();
    }

    public String getName() {
        return name;
    }
    public String getEmail() {
        return email;
    }

    public List<BorrowedItem> getBorrowedItems() {
        return List.copyOf(new ArrayList<>(borrowedItems.values()));
    }

    public int getTotalBorrowedUnits() {
        int totalUnits = 0;
        for (BorrowedItem item : borrowedItems.values()) {
            totalUnits += item.getQuantity();
        }
        return totalUnits;
    }

    public int getBorrowedQuantity(int itemId) {
        BorrowedItem item = borrowedItems.get(itemId);
        return item != null ? item.getQuantity() : 0;
    }

    void recordBorrowedItem(Equipment equipment, int quantity) {
        if (equipment == null || quantity <= 0) {
            throw new IllegalArgumentException("Equipment and positive quantity are required.");
        }
        BorrowedItem existingItem = borrowedItems.get(equipment.getId());
        int updatedQuantity = (existingItem == null ? 0 : existingItem.getQuantity()) + quantity;
        borrowedItems.put(equipment.getId(), new BorrowedItem(equipment.getId(), equipment.getName(), equipment.getCategory(), updatedQuantity));
    }

    void validateReturn(int equipmentId, int quantity) {
        if (equipmentId <= 0) {
            throw new IllegalArgumentException("Equipment ID must be positive.");
        }
        int held = getBorrowedQuantity(equipmentId);

        if(held == 0){
            throw new IllegalArgumentException("Borrower " + email + " has not borrowed equipment ID " + equipmentId + ".");
        }

        if(quantity > held){
            throw new IllegalArgumentException("Borrower " + email + " has only borrowed " + held + " units of equipment ID " + equipmentId + ".");
        }
        
    }

    void recordReturnedItem(int equipmentId, int quantity) {
        validateReturn(equipmentId, quantity);
        BorrowedItem existingItem = borrowedItems.get(equipmentId);
        int remainingQuantity = existingItem.getQuantity() - quantity;
        if (remainingQuantity == 0) {
            borrowedItems.remove(equipmentId);
        } else {
            borrowedItems.put(equipmentId, new BorrowedItem(existingItem.getEquipmentId(), existingItem.getItemName(), existingItem.getCategory(), remainingQuantity));
        }
    }

}
