// Runnable example of the Observer pattern.
public class Main {

    public static void main(String[] args) {
        Stock stock = new Stock("ACME", 100.0);

        PriceObserver mobile = new MobileApp();
        stock.attach(mobile);
        stock.attach(new EmailAlert(110.0));
        stock.attach(new TradingBot());

        // One change reaches every observer. Stock does not know what they do.
        stock.setPrice(105.0);

        System.out.println("---");
        stock.setPrice(112.0);

        System.out.println("---");

        // Observers can leave at run time.
        stock.detach(mobile);
        stock.setPrice(95.0);
    }
}
