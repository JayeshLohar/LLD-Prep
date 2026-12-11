// A concrete class: fills in the steps and overrides the footer hook.
public class InventoryReport extends ReportGenerator {
    @Override
    protected String fetchData() {
        return "Laptop:5;Phone:12";
    }

    @Override
    protected String format(String data) {
        return "Stock: " + data.replace(";", ", ");
    }

    @Override
    protected void printFooter() {
        System.out.println("Low stock: Laptop");
    }
}
