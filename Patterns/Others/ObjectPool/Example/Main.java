// Runnable example of the Object Pool pattern. This version is single-threaded.
public class Main {

    public static void main(String[] args) {
        // Two connections are created once, here, and never again.
        ConnectionPool pool = new ConnectionPool(2);

        System.out.println("---");

        Connection first = pool.acquire();
        first.execute("SELECT 1");
        pool.release(first);

        // The same connection comes back. Nothing new is created.
        Connection second = pool.acquire();
        second.execute("SELECT 2");
        System.out.println("Same object reused: " + (first == second));

        System.out.println("---");

        // Take everything the pool has, then ask for one more.
        Connection other = pool.acquire();
        try {
            pool.acquire();
        } catch (IllegalStateException e) {
            System.out.println("Pool is empty: " + e.getMessage());
        }
        pool.release(second);
        pool.release(other);
    }
}
