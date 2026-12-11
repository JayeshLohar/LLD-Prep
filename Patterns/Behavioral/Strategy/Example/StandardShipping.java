// A concrete strategy: slow and cheap.
public class StandardShipping implements ShippingStrategy {
    @Override
    public double cost(double weightKg) {
        return 5.0 + 1.0 * weightKg;
    }
}
