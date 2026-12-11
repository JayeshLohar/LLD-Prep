// A concrete handler: medium expenses.
public class Manager extends Approver {
    @Override
    protected boolean canApprove(double amount) {
        return amount <= 5_000;
    }

    @Override
    protected String name() {
        return "Manager";
    }
}
