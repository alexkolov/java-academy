public class AgeBasedCalculator implements PremiumCalculator {

    @Override
    public long monthlyPremiumCents(int age) {
        if (age < 25) {
            return 4500;
        }
        return 2000 + age * 20;
    }
}
