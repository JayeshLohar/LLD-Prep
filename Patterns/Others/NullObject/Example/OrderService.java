// The client: it always calls logger.log(...), with no "if (logger != null)".
public class OrderService {
    private final Logger logger;

    public OrderService(Logger logger) {
        this.logger = logger;
    }

    public void placeOrder(String item) {
        logger.log("Placing order for " + item);
        System.out.println("Order placed: " + item);
        logger.log("Order done");
    }
}
