public class QuoteService {
    // TODO 3: store the calculator in a private final field.

    QuoteService(PremiumCalculator calculator) {
    }

    // TODO 4: return e.g. "Monthly premium for age 30: 20.00 EUR" – ask the calculator for the cents
    //         and format them with euros(...).
    String quote(int age) {
        return "TODO";
    }

    private static String euros(long cents) {
        return cents / 100 + "." + "%02d".formatted(cents % 100) + " EUR";
    }
}
