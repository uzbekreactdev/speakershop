public class Order {
    private final int id;
    private final String address;
    private final String paymentOption;
    private final Speaker baseSpeaker;
    private final ICustomOrderPreferences configuredSpeaker;
    private final int quantity;

    public Order(int id, String address, String paymentOption, Speaker baseSpeaker, ICustomOrderPreferences configuredSpeaker, int quantity) {
        this.id = id;
        this.address = address;
        this.paymentOption = paymentOption;
        this.baseSpeaker = baseSpeaker;
        this.configuredSpeaker = configuredSpeaker;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public int getSpeakerId() {
        return baseSpeaker.getId();
    }

    public int getQuantity() {
        return quantity;
    }

    public double getTotalCost() {
        return configuredSpeaker.getCost() * quantity;
    }

    public String getOrderSummary() {
        return "Order #" + id
                + " | Address: " + address
                + " | Payment: " + paymentOption
                + " | Qty: " + quantity
                + " | Total: $" + String.format("%.2f", getTotalCost())
                + "\n    Item: " + configuredSpeaker.getDescription();
    }

    public void confirmOrder(Order newOrder, OrderNotification notificationSubject) {
        Speaker targetSpeaker = DummyData.speakers.stream()
                .filter(c -> c.getId() == newOrder.baseSpeaker.getId())
                .findFirst()
                .orElse(null);

        if (targetSpeaker == null) {
            throw new IllegalArgumentException("Speaker not found with ID: " + newOrder.baseSpeaker.getId());
        }

        if (newOrder.quantity <= 0) {
            throw new IllegalArgumentException("Order quantity must be greater than 0");
        }

        if (targetSpeaker.getStockQuantity() < newOrder.quantity) {
            throw new IllegalStateException("Insufficient stock. Available: " + targetSpeaker.getStockQuantity());
        }

        targetSpeaker.setStockQuantity(targetSpeaker.getStockQuantity() - newOrder.quantity);
        OrderHistory.getInstance().addOrderHistory(newOrder);

        if (notificationSubject != null) {
            notificationSubject.notifyObservers(newOrder);
        }
    }
}