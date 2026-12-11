// The observer: anything that wants to hear about a price change.
public interface PriceObserver {
    void update(String symbol, double price);
}
