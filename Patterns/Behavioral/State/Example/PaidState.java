// A concrete state: paid and waiting to be shipped.
public class PaidState implements OrderState {
    @Override
    public void pay(Order order) {
        System.out.println("Already paid");
    }

    @Override
    public void ship(Order order) {
        System.out.println("Order shipped");
        order.setState(new ShippedState());
    }

    @Override
    public void cancel(Order order) {
        System.out.println("Order cancelled, money refunded");
        order.setState(new CancelledState());
    }
}
