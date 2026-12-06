/** Simulated Telegram channel. */
public class TelegramNotification implements Observer {
    @Override
    public void onOrderNotify(Order order, String event) {
        System.out.println("Telegram notification: Order #" + order.getId() + " " + event
                + " (Total: $" + String.format("%.2f", order.getTotalCost()) + ")");
    }
}
