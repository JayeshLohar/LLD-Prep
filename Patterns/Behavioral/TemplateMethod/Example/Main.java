// Runnable example of the Template Method pattern.
public class Main {

    public static void main(String[] args) {
        // The same generate() runs for both. Only the steps differ.
        ReportGenerator sales = new SalesReport();
        sales.generate();

        System.out.println("---");

        ReportGenerator inventory = new InventoryReport();
        inventory.generate();
    }
}
