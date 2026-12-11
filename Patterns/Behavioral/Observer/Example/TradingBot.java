// A concrete observer: decides to buy or sell on each price.
public class TradingBot implements PriceObserver {
    @Override
    public void update(String symbol, double price) {
        String action = price < 100 ? "BUY" : "SELL";
        System.out.println("TradingBot: " + action + " " + symbol + " at " + price);
    }
}
