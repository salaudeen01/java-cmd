package assessment;

import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public final class Main {
    private final Scanner input;
    private final Inventory inventory;

    private Main(Scanner input, Inventory inventory) {
        this.input = input;
        this.inventory = inventory;
    }

    public static void main(String[] args) {
        Inventory inventory = new Inventory();
        inventory.add("Laptop", Category.COMPUTER, 3);
        inventory.add("Microphone", Category.AUDIO, 4);
        inventory.add("Drill", Category.TOOL, 2);
        try (Scanner scanner = new Scanner(System.in)) {
            new Main(scanner, inventory).run();
        }
    }

    private void run() {
        System.out.println("Equipment Lending Desk — in-memory Java CLI");
        while (true) {
            System.out.println("\n1 List | 2 Add | 3 Search | 4 Borrow | 5 Return | 6 Summary | 7 Borrower Details | 0 Exit");
            try {
                int choice = readInt("Choose: ");
                switch (choice) {
                    case 0: System.out.println("Goodbye. Session data is discarded."); return;
                    case 1: printItems(inventory.list()); break;
                    case 2: add(); break;
                    case 3: printItems(inventory.search(readLine("Name contains: "))); break;
                    case 4: borrow();
                        break;
                    case 5: returnUnits();
                        break;
                    case 6:
                        long[] counts = inventory.totals();
                        System.out.printf("Total: %d | Available: %d | Borrowed: %d%n", counts[0], counts[1], counts[2]);
                        break;
                    case 7: printBorrowers(inventory.listBorrowers());
                        break;
                    default: System.out.println("Choose an option from 0 to 6.");
                }
            } catch (EndOfInputException exception) {
                System.out.println("\nInput ended. Goodbye.");
                return;
            } catch (IllegalArgumentException exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }
    }

    private void add() {
        String name = readLine("Name: ");
        String categoryText = readLine("Category (COMPUTER/AUDIO/TOOL): ");
        Category category;
        try {
            category = Category.valueOf(categoryText.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Use COMPUTER, AUDIO or TOOL.");
        }
        Equipment item = inventory.add(name, category, readInt("Total units: "));
        System.out.println("Added equipment ID " + item.getId() + ".");
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!input.hasNextLine()) throw new EndOfInputException();
        return input.nextLine();
    }

    private int readInt(String prompt) {
        try {
            return Integer.parseInt(readLine(prompt).trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Enter a whole number within Java's int range.");
        }
    }

    private void printItems(List<Equipment> items) {
        if (items.isEmpty()) { System.out.println("No equipment found."); return; }
        System.out.printf("%-5s %-24s %-10s %8s %10s %9s%n", "ID", "Name", "Category", "Total", "Available", "Borrowed");
        for (Equipment item : items) {
            System.out.printf("%-5d %-24s %-10s %8d %10d %9d%n", item.getId(), item.getName(),
                    item.getCategory(), item.getTotal(), item.getAvailable(), item.getBorrowed());
        }
    }

    private void borrow() {
        String name = readLine("Your name: ");
        String email = readLine("Your email: ");
        int id = readInt("Equipment ID: ");
        int quantity = readInt("Quantity: ");
        Borrower borrower = inventory.borrower(id, quantity, name, email);
        System.out.println("Borrowed successfully. " + borrower.getName() + " now has " +
                borrower.getTotalBorrowedUnits() + " total borrowed units.");
    }

    private void returnUnits() {
        String email = readLine("Borrower email: ");
        int id = readInt("Equipment ID: ");
        int quantity = readInt("Quantity: ");
        Borrower borrower = inventory.returnUnits(id, quantity, email);
        System.out.println("Returned successfully. " + borrower.getName() + " now has " +
                borrower.getTotalBorrowedUnits() + " total borrowed units.");
    }


    private void printBorrowers(List<Borrower> borrowers) {
        if (borrowers.isEmpty()) { System.out.println("No borrowers found."); return; }
        for (Borrower borrower : borrowers) {
            System.out.printf("%s (%s) — %d unit(s) borrowed:%n",
                    borrower.getName(), borrower.getEmail(), borrower.getTotalBorrowedUnits());
            List<BorrowedItem> items = borrower.getBorrowedItems();
            if (items.isEmpty()) {
                System.out.println("  (none)");
            } else {
                for (BorrowedItem item : items) {
                    System.out.printf("  - [ID %d] %s (%s) x%d%n",
                            item.getEquipmentId(), item.getItemName(), item.getCategory(), item.getQuantity());
                }
            }
        }
    }

    private static final class EndOfInputException extends RuntimeException { }
}
