public class Main {

    public static void main(String[] args) {
        QuoteService flat = new QuoteService(new FlatRateCalculator());
        IO.println(flat.quote(30));

        // Once AgeBasedCalculator implements PremiumCalculator, remove the // below:
        // QuoteService byAge = new QuoteService(new AgeBasedCalculator());
        // IO.println(byAge.quote(22));
        // IO.println(byAge.quote(65));
    }
}
