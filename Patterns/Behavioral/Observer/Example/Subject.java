// The subject: anything that keeps a list of observers and tells them about changes.
public interface Subject {
    void attach(PriceObserver observer);

    void detach(PriceObserver observer);

    void notifyObservers();
}
