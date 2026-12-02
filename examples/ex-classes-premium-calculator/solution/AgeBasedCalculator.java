public class AgeBasedCalculator implements PremiumCalculator {

    @Override
    public long monthlyPremiumCents(int age) {
        if (age < 25) {
            return 3000;
        }
        if (age >= 60) {
            return 2500;
        }
        return 2000;
    }
}
