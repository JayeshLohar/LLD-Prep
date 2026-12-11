// Refactored version following DRY: the tax rule lives in one place.
public class Refactored {

    static class TaxCalculator {
        private static final double TAX_RATE = 0.18;

        double withTax(double price, int quantity) {
            return price * quantity * (1 + TAX_RATE);
        }
    }

    static class Cart {
        private final TaxCalculator taxCalculator;

        Cart(TaxCalculator taxCalculator) { this.taxCalculator = taxCalculator; }

        double total(double price, int quantity) { return taxCalculator.withTax(price, quantity); }
    }

    static class Invoice {
        private final TaxCalculator taxCalculator;

        Invoice(TaxCalculator taxCalculator) { this.taxCalculator = taxCalculator; }

        double amountDue(double price, int quantity) { return taxCalculator.withTax(price, quantity); }
    }

    static class SalesReport {
        private final TaxCalculator taxCalculator;

        SalesReport(TaxCalculator taxCalculator) { this.taxCalculator = taxCalculator; }

        double revenue(double price, int quantity) { return taxCalculator.withTax(price, quantity); }
    }

    public static void main(String[] args) {
        // Changing TAX_RATE once updates every place.
        TaxCalculator taxCalculator = new TaxCalculator();
        System.out.println(new Cart(taxCalculator).total(100, 2));
        System.out.println(new Invoice(taxCalculator).amountDue(100, 2));
        System.out.println(new SalesReport(taxCalculator).revenue(100, 2));
    }
}
