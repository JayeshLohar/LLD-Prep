import java.util.ArrayDeque;
import java.util.Deque;

// The pool: creates the objects once, hands them out and takes them back.
public class ConnectionPool {
    private final Deque<Connection> available = new ArrayDeque<>();

    public ConnectionPool(int size) {
        for (int i = 1; i <= size; i++) {
            available.push(new Connection(i));
        }
    }

    public Connection acquire() {
        if (available.isEmpty()) {
            throw new IllegalStateException("No connection available");
        }
        return available.pop();
    }

    // The caller must give it back, or the pool slowly runs dry.
    public void release(Connection connection) {
        available.push(connection);
    }
}
