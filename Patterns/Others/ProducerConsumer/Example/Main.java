import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

// Runnable example of the Producer-Consumer pattern.
public class Main {

    public static void main(String[] args) throws InterruptedException {
        // A small queue on purpose: the producer must wait when it is full.
        BlockingQueue<Order> queue = new ArrayBlockingQueue<>(2);

        Producer producer = new Producer(queue, 5);
        Consumer consumer = new Consumer(queue);

        Thread producerThread = new Thread(producer);
        Thread consumerThread = new Thread(consumer);
        producerThread.start();
        consumerThread.start();

        producerThread.join();
        consumerThread.join();

        // Printed after join, so the output does not depend on thread timing.
        System.out.println("Produced: " + producer.produced());
        System.out.println("Consumed: " + consumer.consumed());
        System.out.println("Same order: " + producer.produced().equals(consumer.consumed()));
    }
}
