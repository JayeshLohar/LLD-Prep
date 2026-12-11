// A concrete handler: large expenses. Anything above this limit is not approved by anyone.
public class Director extends Approver {
    @Override
    protected boolean canApprove(double amount) {
        return amount <= 20_000;
    }

    @Override
    protected String name() {
        return "Director";
    }
}
