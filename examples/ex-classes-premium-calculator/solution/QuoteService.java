public class QuoteService {
    private final PremiumCalculator calculator;

    QuoteService(PremiumCalculator calculator) {
        this.calculator = calculator;
    }

    String quote(int age) {
        return "Monthly premium for age " + age + ": " + euros(calculator.monthlyPremiumCents(age));
    }

    private static String euros(long cents) {
        return cents / 100 + "." + "%02d".formatted(cents % 100) + " EUR";
    }
}
