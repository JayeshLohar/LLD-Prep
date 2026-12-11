// The iterator: a way to walk through a collection one item at a time.
public interface Iterator<T> {
    boolean hasNext();

    T next();
}
