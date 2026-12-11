// Violation of YAGNI: features are built "just in case" and nobody asked for them.
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Violation {

    interface Exporter {
        String export(List<String> rows);
    }

    static class CsvExporter implements Exporter {
        public String export(List<String> rows) { return String.join(",", rows); }
    }

    // None of these are needed today: the requirement is only "export to CSV".
    static class JsonExporter implements Exporter {
        public String export(List<String> rows) { return "[\"" + String.join("\",\"", rows) + "\"]"; }
    }

    static class XmlExporter implements Exporter {
        public String export(List<String> rows) { return "<rows>" + String.join("", rows) + "</rows>"; }
    }

    static class ExporterRegistry {
        private final Map<String, Exporter> exporters = new HashMap<>();

        ExporterRegistry() {
            exporters.put("csv", new CsvExporter());
            exporters.put("json", new JsonExporter());
            exporters.put("xml", new XmlExporter());
        }

        Exporter get(String format) { return exporters.get(format); }
    }

    public static void main(String[] args) {
        // Extra code to write, test, document and maintain, for a feature nobody uses.
        System.out.println(new ExporterRegistry().get("csv").export(List.of("a", "b", "c")));
    }
}
