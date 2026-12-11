import java.util.ArrayList;
import java.util.List;

// The client side: it plants many trees, and gets the shared types from the factory.
public class Forest {
    private final TreeTypeFactory factory = new TreeTypeFactory();
    private final List<Tree> trees = new ArrayList<>();

    public void plantTree(int x, int y, String name, String color, String texture) {
        TreeType type = factory.getTreeType(name, color, texture);
        trees.add(new Tree(x, y, type));
    }

    public void draw() {
        for (Tree tree : trees) {
            tree.draw();
        }
    }

    public int getTreeCount() { return trees.size(); }

    public int getTypeCount() { return factory.getTypeCount(); }
}
