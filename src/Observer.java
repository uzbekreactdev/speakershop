/** Observer pattern: a notification channel that reacts to order events. */
public interface Observer {
    void onOrderNotify(Order order, String event);
}
