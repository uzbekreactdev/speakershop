/** A customer order: the chosen speaker, its customisations and delivery/payment info. */
public class Order {
    private final int id;
    private final String address;
    private final String paymentOption;
    private final Speaker baseSpeaker;                    // used for stock handling
    private final ICustomOrderPreferences configuredSpeaker; // speaker + decorators, used for price/description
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

    public Speaker getBaseSpeaker() {
        return baseSpeaker;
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

    /**
     * Places the order: checks stock, reduces it, saves the order
     * in the history and notifies all subscribers.
     */
    public void confirmOrder(Subject notificationSubject) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Order quantity must be greater than 0.");
        }
        if (baseSpeaker.getStockQuantity() < quantity) {
            throw new IllegalStateException("Insufficient stock. Available: " + baseSpeaker.getStockQuantity());
        }

        baseSpeaker.setStockQuantity(baseSpeaker.getStockQuantity() - quantity);
        OrderHistory.getInstance().addOrderHistory(this);

        if (notificationSubject != null) {
            notificationSubject.notifyObservers(this, "has been placed");
        }
    }
}
