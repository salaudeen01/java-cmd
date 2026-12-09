package assessment;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Business rules live here, independent of terminal input/output. */
public final class Inventory {
    private final List<Equipment> equipment = new ArrayList<>();
    private int nextId = 1;
    private final Map<String, Borrower> borrowersByEmail = new LinkedHashMap<>();

    public Equipment add(String name, Category category, int quantity) {
        Equipment item = new Equipment(nextId, name, category, quantity);
        equipment.add(item);
        nextId++;
        return item;
    }

    public List<Borrower> listBorrowers() {
        return List.copyOf(borrowersByEmail.values());
    }

    public List<Equipment> list() {
        return List.copyOf(equipment);
    }

    public Equipment find(int id) {
        for (Equipment item : equipment) {
            if (item.getId() == id) return item;
        }
        throw new IllegalArgumentException("No equipment with ID " + id + ".");
    }

    public List<Equipment> search(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Search text cannot be blank.");
        }
        List<Equipment> matches = new ArrayList<>();
        String normalized = query.trim().toLowerCase(Locale.ROOT);
        for (Equipment item : equipment) {
            if (item.getName().toLowerCase(Locale.ROOT).contains(normalized)) matches.add(item);
        }
        return matches;
    }

    public Borrower borrower(int id, int quantity, String name, String email) {
        String normalizedEmail = Borrower.normalizeEmail(email);
        String normalizedName = Borrower.normalizeName(name);
        Equipment item = find(id);
        if (quantity <= 0 || quantity > item.getAvailable()) {
            throw new IllegalArgumentException("Quantity must be positive and not exceed available units.");
        }

        Borrower borrower = borrowersByEmail.get(normalizedEmail);
        if (borrower != null && !borrower.getName().equalsIgnoreCase(normalizedName)) {
            throw new IllegalArgumentException("Email is already associated with a different name.");
        }
        if (borrower == null) {
            borrower = new Borrower(normalizedName, normalizedEmail);
            borrowersByEmail.put(normalizedEmail, borrower);
        }
        item.borrow(quantity);
        borrower.recordBorrowedItem(item, quantity);
        return borrower;
    }

    public Borrower returnUnits(int id, int quantity, String email) {
        String normalizedEmail = Borrower.normalizeEmail(email);
        Borrower borrower = borrowersByEmail.get(normalizedEmail);
        if (borrower == null) {
            throw new IllegalArgumentException("No borrower found with the provided email.");
        }
        Equipment item = find(id);
        borrower.validateReturn(id, quantity);
        item.returnUnits(quantity);
        borrower.recordReturnedItem(id, quantity);
        return borrower;
    }

    public long[] totals() {
        // Fixed positions: total, available, borrowed. An assessment task replaces this with a named type.
        long[] counts = new long[3];
        for (Equipment item : equipment) {
            counts[0] += item.getTotal();
            counts[1] += item.getAvailable();
            counts[2] += item.getBorrowed();
        }
        return counts;
    }
}
