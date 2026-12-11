// Runnable example of the Facade pattern.
public class Main {

    public static void main(String[] args) {
        OrderFacade orders = new OrderFacade(
                new InventoryService(), new PaymentService(),
                new ShippingService(), new NotificationService());

        // The client makes one call. It does not know the four services or their order.
        System.out.println("Result: " + orders.placeOrder("order-1", 499));
        System.out.println();
        System.out.println("Result: " + orders.placeOrder("order-2", 50_000));
    }
}
