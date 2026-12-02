// Depends only on the interface – it works with ANY PremiumCalculator.
public class QuoteService {
    private final PremiumCalculator calculator;

    QuoteService(PremiumCalculator calculator) {
        this.calculator = calculator;
    }

    String quote(int age) {
        return "Age " + age + ": " + calculator.monthlyPremiumCents(age) + " cents/month, "
                + calculator.yearlyPremiumCents(age) + " cents/year";
    }
}
