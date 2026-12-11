import java.time.LocalDateTime;

// Runnable example of the Builder pattern.
public class Main {

    public static void main(String[] args) {
        // Only the fields we care about are set, and the code reads like a sentence.
        CalendarEvent standup = new CalendarEvent.Builder()
                .title("Daily standup")
                .start(LocalDateTime.of(2026, 12, 14, 9, 30))
                .end(LocalDateTime.of(2026, 12, 14, 9, 45))
                .build();
        System.out.println(standup);

        CalendarEvent review = new CalendarEvent.Builder()
                .title("Design review")
                .start(LocalDateTime.of(2026, 12, 15, 14, 0))
                .end(LocalDateTime.of(2026, 12, 15, 15, 0))
                .location("Room 4")
                .attendee("Asha")
                .attendee("Ravi")
                .build();
        System.out.println(review);

        // An invalid event is rejected before it exists.
        try {
            new CalendarEvent.Builder().title("No times").build();
        } catch (IllegalStateException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}
