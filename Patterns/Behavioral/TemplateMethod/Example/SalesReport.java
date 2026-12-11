// A concrete class: fills in the steps. It keeps the default (empty) footer.
public class SalesReport extends ReportGenerator {
    @Override
    protected String fetchData() {
        return "120,80,200";
    }

    @Override
    protected String format(String data) {
        return "Sales per day: " + data;
    }
}
