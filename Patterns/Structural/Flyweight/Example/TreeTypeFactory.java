import java.util.HashMap;
import java.util.Map;

// The flyweight factory: it makes sure each kind of tree is created only once, then reuses it.
public class TreeTypeFactory {
    private final Map<String, TreeType> cache = new HashMap<>();

    public TreeType getTreeType(String name, String color, String texture) {
        String key = name + "|" + color + "|" + texture;
        return cache.computeIfAbsent(key, k -> new TreeType(name, color, texture));
    }

    public int getTypeCount() {
        return cache.size();
    }
}
