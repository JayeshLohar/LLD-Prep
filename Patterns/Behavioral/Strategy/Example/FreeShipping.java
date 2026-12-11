// A concrete strategy: a promotion where the shop pays.
public class FreeShipping implements ShippingStrategy {
    @Override
    public double cost(double weightKg) {
        return 0.0;
    }
}
