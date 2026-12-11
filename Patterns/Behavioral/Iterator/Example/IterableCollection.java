// The collection: anything that can give out an iterator.
public interface IterableCollection<T> {
    Iterator<T> createIterator();
}
