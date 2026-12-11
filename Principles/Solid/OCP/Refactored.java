// Refactored version following Open/Closed Principle: new discounts are added, not edited in.
public class Refactored {

    interface DiscountPolicy {
        double apply(double amount);
    }

    static class RegularDiscount implements DiscountPolicy {
        public double apply(double amount) { return amount * 0.95; }
    }

    static class PremiumDiscount implements DiscountPolicy {
        public double apply(double amount) { return amount * 0.90; }
    }

    // New requirement: add a class. Nothing above or below changes.
    static class StudentDiscount implements DiscountPolicy {
        public double apply(double amount) { return amount * 0.85; }
    }

    static class DiscountCalculator {
        double apply(DiscountPolicy policy, double amount) {
            return policy.apply(amount);
        }
    }

    public static void main(String[] args) {
        DiscountCalculator calculator = new DiscountCalculator();
        System.out.println(calculator.apply(new RegularDiscount(), 100));
        System.out.println(calculator.apply(new PremiumDiscount(), 100));
        System.out.println(calculator.apply(new StudentDiscount(), 100));
    }
}
