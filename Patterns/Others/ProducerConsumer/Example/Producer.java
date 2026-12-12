import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;

// The producer: creates orders and puts them in the shared queue.
public class Producer implements Runnable {
    private final BlockingQueue<Order> queue;
    private final int count;
    private final List<String> produced = new ArrayList<>();

    public Producer(BlockingQueue<Order> queue, int count) {
        this.queue = queue;
        this.count = count;
    }

    @Override
    public void run() {
        try {
            for (int i = 1; i <= count; i++) {
                Order order = new Order("Order-" + i);
                queue.put(order);                 // waits if the queue is full
                produced.add(order.id());
            }
            queue.put(Order.POISON);              // tell the consumer there is no more work
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Read it only after the thread has finished (after join).
    public List<String> produced() {
        return produced;
    }
}
