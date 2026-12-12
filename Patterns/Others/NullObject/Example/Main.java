// Runnable example of the Null Object pattern.
public class Main {

    public static void main(String[] args) {
        // With a real logger, the service logs.
        new OrderService(new ConsoleLogger()).placeOrder("Laptop");

        System.out.println("---");

        // With "no logger", pass the null object. The service code is the same.
        new OrderService(new NullLogger()).placeOrder("Phone");
    }
}
