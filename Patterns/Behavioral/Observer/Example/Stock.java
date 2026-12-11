import java.util.ArrayList;
import java.util.List;

// The concrete subject: holds the price and tells every observer when it changes.
public class Stock implements Subject {
    private final String symbol;
    private final List<PriceObserver> observers = new ArrayList<>();
    private double price;

    public Stock(String symbol, double price) {
        this.symbol = symbol;
        this.price = price;
    }

    @Override
    public void attach(PriceObserver observer) {
        observers.add(observer);
    }

    @Override
    public void detach(PriceObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (PriceObserver observer : observers) {
            observer.update(symbol, price);
        }
    }

    public void setPrice(double price) {
        this.price = price;
        notifyObservers();
    }
}
