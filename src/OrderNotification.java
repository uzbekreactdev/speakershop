import java.util.ArrayList;
import java.util.List;

public class OrderNotification implements Subject {
    private final List<Observer> observersList = new ArrayList<>();

    @Override
    public void addObserver(Observer observer) {
        if (!observersList.contains(observer)) {
            observersList.add(observer);
        }
    }

    @Override
    public void removeObserver(Observer observer) {
        observersList.remove(observer);
    }

    @Override
    public void notifyObservers(Order order) {
        for (Observer observer : observersList) {
            observer.onOrderNotify(order);
        }
    }
}