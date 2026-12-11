import java.util.HashMap;
import java.util.Map;

// Keeps ready-made prototypes by name and hands out copies, never the originals.
public class DocumentRegistry {
    private final Map<String, Document> prototypes = new HashMap<>();

    public void register(String name, Document prototype) {
        prototypes.put(name, prototype);
    }

    public Document create(String name) {
        Document prototype = prototypes.get(name);
        if (prototype == null) {
            throw new IllegalArgumentException("No prototype named " + name);
        }
        return prototype.copy();
    }
}
