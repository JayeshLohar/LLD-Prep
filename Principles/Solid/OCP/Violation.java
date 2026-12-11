// Violation of Open/Closed Principle: adding a new customer type means editing existing code.
public class Violation {

    static class DiscountCalculator {
        double apply(String customerType, double amount) {
            if (customerType.equals("REGULAR")) {
                return amount * 0.95;
            } else if (customerType.equals("PREMIUM")) {
                return amount * 0.90;
            }
            // New type (e.g. "STUDENT")? Edit this method again and risk breaking the old ones.
            return amount;
        }
    }

    public static void main(String[] args) {
        DiscountCalculator calculator = new DiscountCalculator();
        System.out.println(calculator.apply("REGULAR", 100));
        System.out.println(calculator.apply("PREMIUM", 100));
    }
}
