import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// The product. Its constructor is private, so the only way to make one is through the Builder.
public class CalendarEvent {
    private final String title;
    private final LocalDateTime start;
    private final LocalDateTime end;
    private final String location;
    private final List<String> attendees;

    private CalendarEvent(Builder builder) {
        this.title = builder.title;
        this.start = builder.start;
        this.end = builder.end;
        this.location = builder.location;
        this.attendees = Collections.unmodifiableList(new ArrayList<>(builder.attendees));
    }

    @Override
    public String toString() {
        return title + " | " + start + " to " + end
                + " | location: " + (location == null ? "none" : location)
                + " | attendees: " + attendees;
    }

    // The builder collects the values step by step. Each setter returns "this" so calls can be chained.
    public static class Builder {
        private String title;
        private LocalDateTime start;
        private LocalDateTime end;
        private String location;
        private final List<String> attendees = new ArrayList<>();

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder start(LocalDateTime start) {
            this.start = start;
            return this;
        }

        public Builder end(LocalDateTime end) {
            this.end = end;
            return this;
        }

        public Builder location(String location) {
            this.location = location;
            return this;
        }

        public Builder attendee(String attendee) {
            this.attendees.add(attendee);
            return this;
        }

        // All checks happen here, so an invalid event can never exist.
        public CalendarEvent build() {
            if (title == null || title.isBlank()) {
                throw new IllegalStateException("title is required");
            }
            if (start == null || end == null) {
                throw new IllegalStateException("start and end are required");
            }
            if (!end.isAfter(start)) {
                throw new IllegalStateException("end must be after start");
            }
            return new CalendarEvent(this);
        }
    }
}
