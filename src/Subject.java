/** Observer pattern: the publisher that keeps and notifies its subscribers. */
public interface Subject {
    void addObserver(Observer observer);
    void removeObserver(Observer observer);
    void notifyObservers(Order order, String event);
}
