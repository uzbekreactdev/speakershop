import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Console entry point: menu, order flow, customisation, payment and notifications. */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static int nextOrderId = 1001;

    public static void main(String[] args) {
        DummyData.initSpeakers();

        // Observer pattern: both channels are subscribed by default.
        Subject notifications = new OrderNotification();
        Observer email = new EmailNotification();
        Observer telegram = new TelegramNotification();
        notifications.addObserver(email);
        notifications.addObserver(telegram);

        try {
            boolean running = true;
            while (running) {
                printMenu();
                String choice = scanner.nextLine().trim();

                switch (choice) {
                    case "1":
                        printSpeakers();
                        break;
                    case "2":
                        createOrder(notifications);
                        break;
                    case "3":
                        undoLastOrder(notifications);
                        break;
                    case "4":
                        printOrderHistory();
                        break;
                    case "5":
                        configureNotifications(notifications, email, telegram);
                        break;
                    case "0":
                        running = false;
                        System.out.println("Exiting application. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            }
        } catch (NoSuchElementException e) {
            // Input stream was closed (e.g. Ctrl+D): exit politely instead of crashing.
            System.out.println("\nInput closed. Exiting application.");
        }
        scanner.close();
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

    private static void createOrder(Subject notifications) {
        boolean inStock = DummyData.getSpeakers().stream().anyMatch(s -> s.getStockQuantity() > 0);
        if (!inStock) {
            System.out.println("Sorry, all speakers are currently out of stock.");
            return;
        }

        Speaker speaker = chooseSpeaker();
        if (speaker == null) {
            System.out.println("Order cancelled.");
            return;
        }
        int quantity = chooseQuantity(speaker);

        // Works with the abstract type, so it can hold a speaker or any decorator chain.
        ICustomOrderPreferences item = customizeItem(speaker);

        String address = readRequired("Enter Delivery Address: ", "Delivery address cannot be empty.");
        PaymentMethod payment = choosePayment();

        Order order = new Order(nextOrderId, address, payment.getName(), speaker, item, quantity);
        System.out.println("\n--- Order Review ---");
        System.out.println(order.getOrderSummary());

        if (!askPlaceOrCancel()) {
            System.out.println("Order cancelled. Nothing was charged.");
            return;
        }

        if (!payment.pay(order.getTotalCost())) {
            System.out.println("Payment failed. The order was not placed.");
            return;
        }

        try {
            order.confirmOrder(notifications);
            nextOrderId++;
            System.out.println("Order placed successfully:\n" + order.getOrderSummary());
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Order failed: " + e.getMessage());
        }
    }

    /** Returns the chosen speaker, or null if the user cancels with 0. */
    private static Speaker chooseSpeaker() {
        printSpeakers();
        while (true) {
            System.out.print("Enter Speaker ID (0 to cancel): ");
            String raw = scanner.nextLine().trim();
            if (raw.equals("0")) {
                return null;
            }
            Integer id = parseInt(raw);
            if (id == null) {
                System.out.println("Invalid input. Please enter a numeric Speaker ID.");
                continue;
            }
            Speaker found = DummyData.getSpeakers().stream()
                    .filter(s -> s.getId() == id)
                    .findFirst()
                    .orElse(null);

            if (found == null) {
                System.out.println("Speaker ID not found. Please enter a valid ID from the list above.");
            } else if (found.getStockQuantity() <= 0) {
                System.out.println("Sorry, this item is out of stock. Please select another speaker.");
            } else {
                System.out.println("Selected: " + found.getDescription());
                return found;
            }
        }
    }

    private static int chooseQuantity(Speaker speaker) {
        while (true) {
            System.out.print("Enter Quantity (1 - " + speaker.getStockQuantity() + "): ");
            Integer qty = parseInt(scanner.nextLine());
            if (qty == null) {
                System.out.println("Invalid input. Please enter a valid number for quantity.");
            } else if (qty <= 0) {
                System.out.println("Quantity must be greater than 0.");
            } else if (qty > speaker.getStockQuantity()) {
                System.out.println("Insufficient stock. Only " + speaker.getStockQuantity() + " available.");
            } else {
                return qty;
            }
        }
    }

    // ---------- Customisation (Decorator pattern) ----------

    private static ICustomOrderPreferences customizeItem(Speaker speaker) {
        ICustomOrderPreferences item = speaker;
        boolean done = false;

        while (!done) {
            System.out.println("\n--- Customisation ---");
            System.out.println("1. Add a preference");
            System.out.println("2. Undo last preference");
            System.out.println("3. Continue to delivery");
            System.out.print("Select an option: ");

            switch (scanner.nextLine().trim()) {
                case "1":
                    item = addPreference(speaker, item);
                    break;
                case "2":
                    item = undoPreference(item);
                    break;
                case "3":
                    done = true;
                    break;
                default:
                    System.out.println("Invalid option. Please enter 1, 2 or 3.");
            }
        }
        return item;
    }

    private static ICustomOrderPreferences addPreference(Speaker speaker, ICustomOrderPreferences item) {
        System.out.println("\n--- Available Custom Preferences ---");
        for (CustomPreference p : speaker.getAvailablePreferences()) {
            System.out.println(p.getId() + ": " + p.getTitle() + " (+$" + String.format("%.2f", p.getExtraPrice()) + ")");
        }
        System.out.print("Enter Preference ID (0 to go back): ");
        Integer id = parseInt(scanner.nextLine());

        if (id == null) {
            System.out.println("Invalid input. Please enter a numeric Preference ID.");
            return item;
        }
        if (id == 0) {
            return item;
        }

        // Wrap the current item in a new decorator that matches the speaker type.
        SpeakerDecorator decorator = speaker.createDecorator(item);
        try {
            decorator.addCustomPreference(id);
            System.out.println("Added \"" + decorator.getPreference().getTitle() + "\".");
            printItemStatus(decorator);
            return decorator;
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return item;
        }
    }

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

    // ---------- Payment (simulated) ----------

    private static PaymentMethod choosePayment() {
        System.out.println("\n--- Payment (simulation, no real charge) ---");
        while (true) {
            System.out.println("1. Card");
            System.out.println("2. Cash on delivery");
            System.out.print("Select payment method: ");
            String choice = scanner.nextLine().trim();

            if (choice.equals("2")) {
                return new CashPayment();
            }
            if (choice.equals("1")) {
                while (true) {
                    System.out.print("Enter 16-digit card number (any test number): ");
                    try {
                        return new CardPayment(scanner.nextLine());
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    }
                }
            }
            System.out.println("Invalid option. Please enter 1 or 2.");
        }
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

    // ---------- Undo order and notifications ----------

    private static void undoLastOrder(Subject notifications) {
        Order undone = OrderHistory.getInstance().undoLastOrder();
        if (undone == null) {
            System.out.println("No orders to undo.");
            return;
        }
        System.out.println("Undid order #" + undone.getId()
                + " and restored " + undone.getQuantity() + " unit(s) to stock.");
        notifications.notifyObservers(undone, "has been cancelled");
    }

    private static void configureNotifications(Subject subject, Observer email, Observer telegram) {
        System.out.println("\n1. Enable Email Notification");
        System.out.println("2. Disable Email Notification");
        System.out.println("3. Enable Telegram Notification");
        System.out.println("4. Disable Telegram Notification");
        System.out.print("Choose: ");

        switch (scanner.nextLine().trim()) {
            case "1":
                subject.addObserver(email);
                System.out.println("Email notifications enabled.");
                break;
            case "2":
                subject.removeObserver(email);
                System.out.println("Email notifications disabled.");
                break;
            case "3":
                subject.addObserver(telegram);
                System.out.println("Telegram notifications enabled.");
                break;
            case "4":
                subject.removeObserver(telegram);
                System.out.println("Telegram notifications disabled.");
                break;
            default:
                System.out.println("Invalid option.");
        }
    }

    // ---------- Input helpers ----------

    // Returns null instead of throwing when the text is not a number.
    private static Integer parseInt(String raw) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return null;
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
