// Runnable example of the State pattern.
public class Main {

    public static void main(String[] args) {
        Order order = new Order();

        // The same call behaves differently in each state.
        order.ship();      // not paid yet
        order.pay();
        order.pay();       // already paid
        order.ship();
        order.cancel();    // too late

        System.out.println("---");

        Order other = new Order();
        other.pay();
        other.cancel();
        other.ship();      // cancelled orders cannot ship
    }
}
