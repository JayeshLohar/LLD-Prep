// The context: it holds a strategy and uses it, but does not know which one it is.
public class Order {
    private final double weightKg;
    private ShippingStrategy shipping;

    public Order(double weightKg, ShippingStrategy shipping) {
        this.weightKg = weightKg;
        this.shipping = shipping;
    }

    // The strategy can be swapped while the program runs.
    public void setShipping(ShippingStrategy shipping) {
        this.shipping = shipping;
    }

    public double shippingCost() {
        return shipping.cost(weightKg);
    }
}
