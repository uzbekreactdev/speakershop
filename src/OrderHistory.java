import java.util.ArrayList;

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

    public ArrayList<Order> getOrders() {
        return new ArrayList<>(orders);
    }

    public Order undoLastOrder() {
        if (orders.isEmpty()) {
            return null;
        }
        Order lastOrder = orders.remove(orders.size() - 1);
        Speaker targetSpeaker = DummyData.speakers.stream()
                .filter(s -> s.getId() == lastOrder.getSpeakerId())
                .findFirst()
                .orElse(null);

        if (targetSpeaker != null) {
            targetSpeaker.setStockQuantity(targetSpeaker.getStockQuantity() + lastOrder.getQuantity());
        }
        return lastOrder;
    }

    public boolean removeOrderHistory(int id) {
        Order result = orders.stream()
                .filter(order -> order.getId() == id)
                .findFirst()
                .orElse(null);
        if (result != null) {
            orders.remove(result);
            return true;
        }
        return false;
    }
}