// Refactored version following Interface Segregation Principle: small interfaces, each class picks what it supports.
public class Refactored {

    interface Printer { void print(String document); }
    interface Scanner { void scan(String document); }
    interface Fax { void fax(String document); }

    // A basic printer only promises to print.
    static class BasicPrinter implements Printer {
        public void print(String document) { System.out.println("Printing " + document); }
    }

    // An office device can do everything, so it implements all three.
    static class OfficePrinter implements Printer, Scanner, Fax {
        public void print(String document) { System.out.println("Printing " + document); }
        public void scan(String document) { System.out.println("Scanning " + document); }
        public void fax(String document) { System.out.println("Faxing " + document); }
    }

    // Clients ask only for what they need.
    static void archive(Scanner scanner, String document) {
        scanner.scan(document);
    }

    public static void main(String[] args) {
        Printer basic = new BasicPrinter();
        basic.print("report.pdf");

        OfficePrinter office = new OfficePrinter();
        office.print("report.pdf");
        archive(office, "report.pdf");
        // archive(basic, ...) does not compile, so the mistake is caught early.
    }
}
