// The handler: it either handles a request or passes it to the next handler in the chain.
public abstract class Approver {
    private Approver next;

    // Returns the handler it was given, so calls can be chained: a.setNext(b).setNext(c).
    public Approver setNext(Approver next) {
        this.next = next;
        return next;
    }

    public void approve(double amount) {
        if (canApprove(amount)) {
            System.out.println(name() + " approved " + amount);
        } else if (next != null) {
            next.approve(amount);
        } else {
            System.out.println("Nobody can approve " + amount);
        }
    }

    protected abstract boolean canApprove(double amount);

    protected abstract String name();
}
