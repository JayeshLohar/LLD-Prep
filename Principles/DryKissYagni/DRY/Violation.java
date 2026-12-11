// Violation of DRY: the same tax rule is copied into three places.
public class Violation {

    static class Cart {
        double total(double price, int quantity) {
            return price * quantity * 1.18;      // 18% tax
        }
    }

    static class Invoice {
        double amountDue(double price, int quantity) {
            return price * quantity * 1.18;      // 18% tax (copy)
        }
    }

    static class SalesReport {
        double revenue(double price, int quantity) {
            return price * quantity * 1.18;      // 18% tax (copy)
        }
    }

    public static void main(String[] args) {
        // If the tax changes to 20%, all three places must be found and edited.
        // Miss one and the cart, invoice and report show different amounts.
        System.out.println(new Cart().total(100, 2));
        System.out.println(new Invoice().amountDue(100, 2));
        System.out.println(new SalesReport().revenue(100, 2));
    }
}
