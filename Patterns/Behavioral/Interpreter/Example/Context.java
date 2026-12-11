import java.util.HashMap;
import java.util.Map;

// The context: the values of the variables used while evaluating.
public class Context {
    private final Map<String, Integer> variables = new HashMap<>();

    public void set(String name, int value) {
        variables.put(name, value);
    }

    public int get(String name) {
        return variables.get(name);
    }
}
