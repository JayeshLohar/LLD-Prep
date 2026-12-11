// A concrete state: on its way. Nothing can change it any more.
public class ShippedState implements OrderState {
    @Override
    public void pay(Order order) {
        System.out.println("Already paid");
    }

    @Override
    public void ship(Order order) {
        System.out.println("Already shipped");
    }

    @Override
    public void cancel(Order order) {
        System.out.println("Cannot cancel: already shipped");
    }
}
