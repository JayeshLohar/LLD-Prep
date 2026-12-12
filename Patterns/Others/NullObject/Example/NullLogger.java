// The null object: a real Logger that does nothing.
// It stands in for "no logger", so callers never need a null check.
public class NullLogger implements Logger {
    @Override
    public void log(String message) {
        // intentionally empty
    }
}
