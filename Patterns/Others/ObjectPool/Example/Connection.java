// The pooled object: expensive to create, so it is made once and reused.
public class Connection {
    private final int id;

    public Connection(int id) {
        this.id = id;
        System.out.println("Created connection #" + id);   // pretend this is slow
    }

    public void execute(String sql) {
        System.out.println("Connection #" + id + " runs: " + sql);
    }

    public int id() {
        return id;
    }
}
