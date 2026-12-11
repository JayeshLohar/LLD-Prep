// A small mutable object inside the document. It must be copied too, or clones would share it.
public class Style implements Prototype<Style> {
    private String font;
    private int size;

    public Style(String font, int size) {
        this.font = font;
        this.size = size;
    }

    public void setFont(String font) { this.font = font; }

    public void setSize(int size) { this.size = size; }

    @Override
    public Style copy() {
        return new Style(font, size);
    }

    @Override
    public String toString() {
        return font + " " + size + "pt";
    }
}
