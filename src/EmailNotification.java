public class EmailNotification implements Observer {
    @Override
    public void onOrderNotify(Order order) {
        System.out.println("Email notification: ID " + order.getId()
                + " order has been successfully created (Total: $" + String.format("%.2f", order.getTotalCost()) + ")");
    }
}