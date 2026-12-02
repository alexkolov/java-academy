public class FlatRateCalculator implements PremiumCalculator {

    @Override
    public long monthlyPremiumCents(int age) {
        return 3000;
    }
}
