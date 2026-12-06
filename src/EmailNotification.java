/** Simulated e-mail channel. */
public class EmailNotification implements Observer {
    @Override
    public void onOrderNotify(Order order, String event) {
        System.out.println("Email notification: Order #" + order.getId() + " " + event
                + " (Total: $" + String.format("%.2f", order.getTotalCost()) + ")");
    }
}
