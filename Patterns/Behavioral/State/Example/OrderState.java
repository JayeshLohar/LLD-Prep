// The state: what an order can do in one stage of its life.
public interface OrderState {
    void pay(Order order);

    void ship(Order order);

    void cancel(Order order);
}
