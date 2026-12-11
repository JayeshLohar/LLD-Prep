import java.util.ArrayList;
import java.util.List;

// A concrete prototype. Making one from scratch is "expensive" (many fields to set), so we copy a ready one.
public class Document implements Prototype<Document> {
    private String title;
    private String body;
    private final Style style;
    private final List<String> tags;

    public Document(String title, String body, Style style, List<String> tags) {
        this.title = title;
        this.body = body;
        this.style = style;
        this.tags = tags;
    }

    // Copy constructor. It makes a deep copy: the style and the tag list are copied, not shared.
    private Document(Document other) {
        this.title = other.title;
        this.body = other.body;
        this.style = other.style.copy();
        this.tags = new ArrayList<>(other.tags);
    }

    @Override
    public Document copy() {
        return new Document(this);
    }

    public void setTitle(String title) { this.title = title; }

    public void setBody(String body) { this.body = body; }

    public Style getStyle() { return style; }

    public void addTag(String tag) { tags.add(tag); }

    @Override
    public String toString() {
        return title + " | " + body + " | " + style + " | tags: " + tags;
    }
}
