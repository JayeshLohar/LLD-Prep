import java.util.ArrayList;
import java.util.List;

// Runnable example of the Prototype pattern.
public class Main {

    public static void main(String[] args) {
        // Set up the template once.
        Document template = new Document("Weekly report", "Summary goes here",
                new Style("Georgia", 12), new ArrayList<>(List.of("report")));

        DocumentRegistry registry = new DocumentRegistry();
        registry.register("weekly-report", template);

        // Make two documents from the template, then change each one.
        Document teamA = registry.create("weekly-report");
        teamA.setTitle("Team A report");
        teamA.getStyle().setSize(16);
        teamA.addTag("team-a");

        Document teamB = registry.create("weekly-report");
        teamB.setTitle("Team B report");
        teamB.setBody("Shipped the new login");

        // The template and the other copy are not affected, because each copy is a deep copy.
        System.out.println(template);
        System.out.println(teamA);
        System.out.println(teamB);
    }
}
