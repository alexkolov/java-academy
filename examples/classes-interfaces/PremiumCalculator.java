// The contract: WHAT a premium calculator can do – not how.
public interface PremiumCalculator {

    long monthlyPremiumCents(int age);

    // A default method: shared behavior built on top of the abstract method.
    default long yearlyPremiumCents(int age) {
        return monthlyPremiumCents(age) * 12;
    }
}
