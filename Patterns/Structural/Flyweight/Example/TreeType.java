// The flyweight: it holds the data that is the same for many trees (the shared, "intrinsic" part).
// It is immutable, so it is safe to share.
public class TreeType {
    private final String name;
    private final String color;
    private final String texture;

    public TreeType(String name, String color, String texture) {
        this.name = name;
        this.color = color;
        this.texture = texture;
    }

    // The position (the "extrinsic" part) is passed in, because it is different for every tree.
    public void draw(int x, int y) {
        System.out.println("Draw " + name + " (" + color + ", " + texture + ") at (" + x + ", " + y + ")");
    }
}
