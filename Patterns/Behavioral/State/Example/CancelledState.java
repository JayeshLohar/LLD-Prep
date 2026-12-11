// A concrete state: the end of the road. Every action is refused.
public class CancelledState implements OrderState {
    @Override
    public void pay(Order order) {
        System.out.println("Cannot pay: order is cancelled");
    }

    @Override
    public void ship(Order order) {
        System.out.println("Cannot ship: order is cancelled");
    }

    @Override
    public void cancel(Order order) {
        System.out.println("Already cancelled");
    }
}
