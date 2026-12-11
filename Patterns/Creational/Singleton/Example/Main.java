// Runnable example of the Singleton pattern.
public class Main {

    public static void main(String[] args) throws InterruptedException {
        AppConfig first = AppConfig.getInstance();
        AppConfig second = AppConfig.getInstance();

        first.setEnvironment("prod");

        System.out.println(second.getEnvironment());  // prod: same object, same state
        System.out.println(first == second);          // true

        // Same instance even when many threads ask at once.
        Runnable task = () -> System.out.println(
                Thread.currentThread().getName() + " -> " + System.identityHashCode(AppConfig.getInstance()));
        Thread t1 = new Thread(task, "T1");
        Thread t2 = new Thread(task, "T2");
        t1.start();
        t2.start();
        t1.join();
        t2.join();
    }
}
