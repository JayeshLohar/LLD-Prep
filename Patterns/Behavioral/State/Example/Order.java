// The context: it holds the current state and hands every action to it.
// There is no if / else on the status here.
public class Order {
    private OrderState state = new NewState();

    // The states call this to move the order to the next stage.
    void setState(OrderState state) {
        this.state = state;
    }

    public void pay() {
        state.pay(this);
    }

    public void ship() {
        state.ship(this);
    }

    public void cancel() {
        state.cancel(this);
    }
}
