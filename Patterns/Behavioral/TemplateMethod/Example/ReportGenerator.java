// The abstract class: generate() is the template. It fixes the order of the steps.
public abstract class ReportGenerator {

    // The template method. final, so subclasses cannot change the order.
    public final void generate() {
        String data = fetchData();
        String body = format(data);
        printHeader();
        System.out.println(body);
        printFooter();
    }

    // Steps every subclass must provide.
    protected abstract String fetchData();

    protected abstract String format(String data);

    // Same for every report, so it lives here.
    private void printHeader() {
        System.out.println("=== Report ===");
    }

    // A hook: it does nothing by default, and a subclass may override it.
    protected void printFooter() {
    }
}
