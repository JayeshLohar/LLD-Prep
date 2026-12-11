// A concrete strategy: fast and costly.
public class ExpressShipping implements ShippingStrategy {
    @Override
    public double cost(double weightKg) {
        return 15.0 + 2.5 * weightKg;
    }
}
