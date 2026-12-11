// Violation of Interface Segregation Principle: a class is forced to implement methods it cannot support.
public class Violation {

    interface MultiFunctionDevice {
        void print(String document);
        void scan(String document);
        void fax(String document);
    }

    static class OfficePrinter implements MultiFunctionDevice {
        public void print(String document) { System.out.println("Printing " + document); }
        public void scan(String document) { System.out.println("Scanning " + document); }
        public void fax(String document) { System.out.println("Faxing " + document); }
    }

    // A basic printer can only print, but it must still provide scan() and fax().
    static class BasicPrinter implements MultiFunctionDevice {
        public void print(String document) { System.out.println("Printing " + document); }
        public void scan(String document) { throw new UnsupportedOperationException("Cannot scan"); }
        public void fax(String document) { throw new UnsupportedOperationException("Cannot fax"); }
    }

    public static void main(String[] args) {
        MultiFunctionDevice device = new BasicPrinter();
        device.print("report.pdf");
        try {
            device.scan("report.pdf");
        } catch (UnsupportedOperationException e) {
            System.out.println("Surprise: " + e.getMessage());
        }
    }
}
