// A concrete handler: small expenses only.
public class TeamLead extends Approver {
    @Override
    protected boolean canApprove(double amount) {
        return amount <= 1_000;
    }

    @Override
    protected String name() {
        return "TeamLead";
    }
}
