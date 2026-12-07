public class TelegramNotification implements Observer {
    @Override
    public void onOrderNotify(Order order) {
        System.out.println("Telegram notification: ID " + order.getId()
                + " order has been successfully created (Total: $" + String.format("%.2f", order.getTotalCost()) + ")");
    }
}