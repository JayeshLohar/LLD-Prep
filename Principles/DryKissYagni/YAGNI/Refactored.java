// Refactored version following YAGNI: build only what is needed today.
import java.util.List;

public class Refactored {

    static class CsvExporter {
        String export(List<String> rows) {
            return String.join(",", rows);
        }
    }

    public static void main(String[] args) {
        // When JSON is really requested, add it then.
        System.out.println(new CsvExporter().export(List.of("a", "b", "c")));
    }
}
