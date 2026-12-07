import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static int nextOrderId = 1;

    public static void main(String[] args) {
        DummyData.initSpeakers();

        System.out.println("Welcome to the Speaker Shop");
        OrderNotification orderNotification = new OrderNotification();
        orderNotification.addObserver(new EmailNotification());
        orderNotification.addObserver(new TelegramNotification());

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu();
                int choice = readInt(scanner, "Select an option: ");

                switch (choice) {
                    case 1 -> displaySpeakers();
                    case 2 -> createOrderFlow(scanner, orderNotification);
                    case 3 -> undoLastOrderFlow();
                    case 4 -> cancelOrderByIdFlow(scanner);
                    case 5 -> displayOrderHistory();
                    case 6 -> {
                        System.out.println("Exiting application.");
                        running = false;
                    }
                    default -> System.out.println("Invalid option. Please choose between 1 and 6.");
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=== Speaker Store Menu ===");
        System.out.println("1. View available speakers");
        System.out.println("2. Create a new order");
        System.out.println("3. Undo last order (restores stock)");
        System.out.println("4. Cancel order by ID (restores stock)");
        System.out.println("5. View order history");
        System.out.println("6. Exit");
    }

    private static void displaySpeakers() {
        List<Speaker> speakers = DummyData.getSpeakers();
        List<Speaker> availableSpeakers = speakers.stream()
                .filter(s -> s.getStockQuantity() > 0)
                .toList();

        if (availableSpeakers.isEmpty()) {
            System.out.println("No available speakers in stock.");
            return;
        }

        System.out.println("\n--- Available Speakers ---");
        for (Speaker speaker : availableSpeakers) {
            System.out.println(speaker.getDescription());
        }
    }

    public static void createOrderFlow(Scanner scanner, OrderNotification notificationSubject) {
        displaySpeakers();
        int speakerId = readInt(scanner, "Enter Speaker ID to order: ");
        Speaker baseSpeaker = findSpeakerById(speakerId);

        if (baseSpeaker == null) {
            System.out.println("Error: Speaker with ID " + speakerId + " not found.");
            return;
        }

        if (baseSpeaker.getStockQuantity() <= 0) {
            System.out.println("This item is not available.");
            return;
        }

        int quantity = readPositiveInt(scanner, "Enter quantity (Available: " + baseSpeaker.getStockQuantity() + "): ");
        if (quantity > baseSpeaker.getStockQuantity()) {
            System.out.println("Error: Requested quantity (" + quantity + ") exceeds available stock (" + baseSpeaker.getStockQuantity() + ").");
            return;
        }

        String address = readNonEmptyLine(scanner, "Enter delivery address: ");

        String paymentResult = "";
        while (true) {
            String paymentOption = readNonEmptyLine(scanner, "Enter payment option (Card or Cash): ");

            if (paymentOption.equalsIgnoreCase("Card")) {
                while (true) {
                    String cardNumber = readNonEmptyLine(scanner, "Enter card number (16 digits only): ");
                    if (cardNumber.length() == 16 && containsOnlyDigits(cardNumber)) {
                        CardPayment cardPayment = new CardPayment(cardNumber);
                        paymentResult = "Card (last 4 digits: ****" + cardPayment.getLastFourCardDigits() + ")";
                        break;
                    }
                    System.out.println("Invalid card number. Please enter exactly 16 digits.");
                }
                break;
            } else if (paymentOption.equalsIgnoreCase("Cash")) {
                paymentResult = "Cash";
                break;
            } else {
                System.out.println("Please write Cash or Card.");
            }
        }

        ICustomOrderPreferences configuredSpeaker = configurePreferencesFlow(scanner, baseSpeaker);
        if (configuredSpeaker == null) {
            System.out.println("Order creation cancelled.");
            return;
        }

        Order order = new Order(nextOrderId++, address, paymentResult, baseSpeaker, configuredSpeaker, quantity);

        try {
            order.confirmOrder(order, notificationSubject);
            System.out.println("Order confirmed successfully:");
            System.out.println(order.getOrderSummary());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            nextOrderId--;
            System.out.println("Could not confirm order: " + ex.getMessage());
        }
    }

    private static ICustomOrderPreferences configurePreferencesFlow(Scanner scanner, Speaker baseSpeaker) {
        if (!(baseSpeaker instanceof ICustomOrderPreferences baseItem)) {
            System.out.println("Error: Selected speaker does not support custom preferences.");
            return null;
        }

        List<CustomPreference> availablePrefs = getPreferencesForSpeaker(baseSpeaker);
        List<Integer> appliedPreferenceIds = new ArrayList<>();
        ICustomOrderPreferences currentItem = baseItem;

        boolean configuring = true;
        while (configuring) {
            System.out.println("\nCurrent configured item: " + currentItem.getDescription());
            System.out.println("Current unit price: $" + String.format("%.2f", currentItem.getCost()));
            System.out.println("1. Add preference");
            System.out.println("2. Remove last preference");
            System.out.println("3. Finish configuration and confirm order");
            System.out.println("4. Cancel order");

            int action = readInt(scanner, "Choose preference action: ");
            switch (action) {
                case 1 -> {
                    if (availablePrefs.isEmpty()) {
                        System.out.println("No preferences available for this speaker type.");
                        break;
                    }
                    printPreferences(availablePrefs);
                    int prefId = readInt(scanner, "Enter Preference ID to add: ");
                    try {
                        ICustomOrderPreferences nextItem = wrapWithPreference(baseSpeaker, currentItem, prefId);
                        currentItem = nextItem;
                        appliedPreferenceIds.add(prefId);
                        System.out.println("Preference added.");
                    } catch (IllegalArgumentException ex) {
                        System.out.println("Error: " + ex.getMessage());
                    }
                }
                case 2 -> {
                    if (appliedPreferenceIds.isEmpty()) {
                        System.out.println("No preferences to remove.");
                    } else {
                        appliedPreferenceIds.remove(appliedPreferenceIds.size() - 1);
                        currentItem = rebuildConfiguredItem(baseSpeaker, baseItem, appliedPreferenceIds);
                        System.out.println("Last preference removed.");
                    }
                }
                case 3 -> configuring = false;
                case 4 -> {
                    return null;
                }
                default -> System.out.println("Invalid choice. Select 1-4.");
            }
        }

        return currentItem;
    }

    private static ICustomOrderPreferences rebuildConfiguredItem(
            Speaker baseSpeaker,
            ICustomOrderPreferences baseItem,
            List<Integer> preferenceIds
    ) {
        ICustomOrderPreferences rebuilt = baseItem;
        for (int prefId : preferenceIds) {
            rebuilt = wrapWithPreference(baseSpeaker, rebuilt, prefId);
        }
        return rebuilt;
    }

    private static ICustomOrderPreferences wrapWithPreference(
            Speaker baseSpeaker,
            ICustomOrderPreferences currentItem,
            int preferenceId
    ) {
        if (baseSpeaker instanceof SmartSpeaker) {
            SmartSpeakerDecorator decorator = new SmartSpeakerDecorator(currentItem);
            decorator.addCustomPreference(preferenceId);
            return decorator;
        }
        if (baseSpeaker instanceof PartySpeaker) {
            PartySpeakerDecorator decorator = new PartySpeakerDecorator(currentItem);
            decorator.addCustomPreference(preferenceId);
            return decorator;
        }
        throw new IllegalArgumentException("Unsupported speaker type for custom preferences.");
    }

    private static List<CustomPreference> getPreferencesForSpeaker(Speaker speaker) {
        if (speaker instanceof SmartSpeaker) {
            return DummyData.getSmartSpeakerPreferences();
        }
        if (speaker instanceof PartySpeaker) {
            return DummyData.getPartySpeakerPreferences();
        }
        return List.of();
    }

    private static void printPreferences(List<CustomPreference> preferences) {
        System.out.println("--- Available Preferences ---");
        for (CustomPreference pref : preferences) {
            System.out.println("ID: " + pref.getId()
                    + " | " + pref.getTitle()
                    + " | +$" + String.format("%.2f", pref.getExtraPrice()));
        }
    }

    public static void undoLastOrderFlow() {
        Order undone = OrderHistory.getInstance().undoLastOrder();
        if (undone == null) {
            System.out.println("No orders in history to undo.");
            return;
        }
        System.out.println("Undid last order and restored stock:");
        System.out.println(undone.getOrderSummary());
    }

    public static void cancelOrderByIdFlow(Scanner scanner) {
        ArrayList<Order> orders = OrderHistory.getInstance().getOrders();
        if (orders.isEmpty()) {
            System.out.println("No orders available to cancel.");
            return;
        }

        int orderId = readInt(scanner, "Enter Order ID to cancel: ");
        Order targetOrder = orders.stream()
                .filter(o -> o.getId() == orderId)
                .findFirst()
                .orElse(null);

        if (targetOrder == null) {
            System.out.println("Order #" + orderId + " not found in history.");
            return;
        }

        Speaker targetSpeaker = findSpeakerById(targetOrder.getSpeakerId());
        if (targetSpeaker != null) {
            targetSpeaker.setStockQuantity(targetSpeaker.getStockQuantity() + targetOrder.getQuantity());
        }

        boolean removed = OrderHistory.getInstance().removeOrderHistory(orderId);
        if (removed) {
            System.out.println("Order #" + orderId + " cancelled and " + targetOrder.getQuantity() + " unit(s) returned to stock.");
        } else {
            System.out.println("Could not cancel Order #" + orderId + ".");
        }
    }

    private static void displayOrderHistory() {
        ArrayList<Order> orders = OrderHistory.getInstance().getOrders();
        if (orders.isEmpty()) {
            System.out.println("Order history is empty.");
            return;
        }
        System.out.println("\n--- Order History ---");
        for (Order order : orders) {
            System.out.println(order.getOrderSummary());
        }
    }

    private static Speaker findSpeakerById(int id) {
        return DummyData.speakers.stream()
                .filter(s -> s.getId() == id)
                .findFirst()
                .orElse(null);
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            int value = readInt(scanner, prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Value must be greater than 0.");
        }
    }

    private static String readNonEmptyLine(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Input cannot be empty.");
        }
    }

    public static boolean containsOnlyDigits(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }
        for (int i = 0; i < input.length(); i++) {
            if (!Character.isDigit(input.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}