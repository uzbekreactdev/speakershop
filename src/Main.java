import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Console entry point: menu, order flow, customisation, payment and notifications. */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static int nextOrderId = 1001;

    public static void main(String[] args) {
        DummyData.initSpeakers();

    }
    // ---------- Menu and listings ----------

    private static void printMenu() {
        System.out.println("\n=== SPEAKER ORDER SYSTEM ===");
        System.out.println("1. View Available Speakers");
        System.out.println("2. Create Order (with Custom Preferences)");
        System.out.println("3. Undo Last Order");
        System.out.println("4. View Order History");
        System.out.println("5. Configure Notifications");
        System.out.println("0. Exit");
        System.out.print("Select an option: ");
    }

    private static void printSpeakers() {
        System.out.println("\n--- Available Speakers ---");
        List<Speaker> available = DummyData.getSpeakers().stream()
                .filter(s -> s.getStockQuantity() > 0)
                .toList();

        if (available.isEmpty()) {
            System.out.println("No speakers currently in stock.");
            return;
        }
        for (Speaker s : available) {
            System.out.println(s.getDetails());
        }
    }

    private static void printOrderHistory() {
        List<Order> history = OrderHistory.getInstance().getOrders();
        System.out.println("\n--- Order History ---");
        if (history.isEmpty()) {
            System.out.println("No orders placed yet.");
            return;
        }
        for (Order o : history) {
            System.out.println(o.getOrderSummary());
        }
    }

    // ---------- Order flow ----------


    // ---------- Customisation (Decorator pattern) ----------




    // Unwraps the outermost decorator, which removes the last added preference.
    private static ICustomOrderPreferences undoPreference(ICustomOrderPreferences item) {
        if (!(item instanceof SpeakerDecorator)) {
            System.out.println("Nothing to undo: no preferences have been added.");
            return item;
        }
        SpeakerDecorator decorator = (SpeakerDecorator) item;
        System.out.println("Removed \"" + decorator.getPreference().getTitle() + "\".");
        ICustomOrderPreferences previous = decorator.getDecorated();
        printItemStatus(previous);
        return previous;
    }

    private static void printItemStatus(ICustomOrderPreferences item) {
        System.out.println("Current item: " + item.getDescription());
        System.out.println("Price per unit: $" + String.format("%.2f", item.getCost()));
    }

    // Returns true for "Place the order", false for "Cancel".
    private static boolean askPlaceOrCancel() {
        while (true) {
            System.out.println("\n1. Place the order");
            System.out.println("2. Cancel");
            System.out.print("Select an option: ");
            String choice = scanner.nextLine().trim();
            if (choice.equals("1")) {
                return true;
            }
            if (choice.equals("2")) {
                return false;
            }
            System.out.println("Invalid option. Please enter 1 or 2.");
        }
    }

    private static String readRequired(String prompt, String errorMessage) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println(errorMessage);
        }
    }
}
