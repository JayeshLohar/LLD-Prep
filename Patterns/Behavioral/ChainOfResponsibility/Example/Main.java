// Runnable example of the Chain of Responsibility pattern.
public class Main {

    public static void main(String[] args) {
        // Build the chain: TeamLead -> Manager -> Director.
        Approver chain = new TeamLead();
        chain.setNext(new Manager()).setNext(new Director());

        // The client always starts at the first handler and does not know who answers.
        chain.approve(500);
        chain.approve(3_000);
        chain.approve(15_000);
        chain.approve(50_000);
    }
}
