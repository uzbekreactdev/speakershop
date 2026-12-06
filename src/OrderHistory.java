import java.util.ArrayList;

/**
 * Singleton: the whole application shares one order history.
 * Uses double-checked locking for safe lazy creation.
 */
public class OrderHistory {
    private static volatile OrderHistory instance;
    private final ArrayList<Order> orders = new ArrayList<>();

    private OrderHistory() {
    }

    public static OrderHistory getInstance() {
        if (instance == null) {
            synchronized (OrderHistory.class) {
                if (instance == null) {
                    instance = new OrderHistory();
                }
            }
        }
        return instance;
    }

    public void addOrderHistory(Order newOrder) {
        orders.add(newOrder);
    }

    // Returns a copy so callers cannot change the history directly.
    public ArrayList<Order> getOrders() {
        return new ArrayList<>(orders);
    }

    /** Removes the most recent order and puts its quantity back into stock. */
    public Order undoLastOrder() {
        if (orders.isEmpty()) {
            return null;
        }
        Order lastOrder = orders.remove(orders.size() - 1);
        Speaker speaker = lastOrder.getBaseSpeaker();
        speaker.setStockQuantity(speaker.getStockQuantity() + lastOrder.getQuantity());
        return lastOrder;
    }
}
