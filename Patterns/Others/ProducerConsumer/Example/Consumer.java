import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;

// The consumer: takes orders from the shared queue and processes them.
public class Consumer implements Runnable {
    private final BlockingQueue<Order> queue;
    private final List<String> consumed = new ArrayList<>();

    public Consumer(BlockingQueue<Order> queue) {
        this.queue = queue;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Order order = queue.take();       // waits if the queue is empty
                if (order == Order.POISON) {
                    break;
                }
                consumed.add(order.id());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Read it only after the thread has finished (after join).
    public List<String> consumed() {
        return consumed;
    }
}
