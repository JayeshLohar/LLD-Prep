// The item that travels from the producer to the consumer.
public class Order {
    // A special marker (poison pill). When the consumer takes it, it stops.
    public static final Order POISON = new Order("STOP");

    private final String id;

    public Order(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }
}
