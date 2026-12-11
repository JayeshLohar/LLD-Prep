// A concrete observer: sends an email only when the price goes above a limit.
public class EmailAlert implements PriceObserver {
    private final double limit;

    public EmailAlert(double limit) {
        this.limit = limit;
    }

    @Override
    public void update(String symbol, double price) {
        if (price > limit) {
            System.out.println("EmailAlert: " + symbol + " crossed " + limit + " (now " + price + ")");
        }
    }
}
