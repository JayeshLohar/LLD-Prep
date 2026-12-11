// A concrete observer: shows the latest price on a phone.
public class MobileApp implements PriceObserver {
    @Override
    public void update(String symbol, double price) {
        System.out.println("MobileApp: " + symbol + " is now " + price);
    }
}
