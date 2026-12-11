// Runnable example of the Strategy pattern.
public class Main {

    public static void main(String[] args) {
        Order order = new Order(2.0, new StandardShipping());
        System.out.println("Standard: " + order.shippingCost());

        // Swap the strategy. The Order class does not change.
        order.setShipping(new ExpressShipping());
        System.out.println("Express: " + order.shippingCost());

        // A new rule is one new class. No if/else is edited anywhere.
        order.setShipping(new FreeShipping());
        System.out.println("Free: " + order.shippingCost());
    }
}
