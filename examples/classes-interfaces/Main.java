public class Main {

    public static void main(String[] args) {
        // The variable type is the interface, the object is a concrete class.
        PremiumCalculator calculator = new AgeBasedCalculator();
        QuoteService service = new QuoteService(calculator);
        IO.println(service.quote(22));
        IO.println(service.quote(40));

        // Swap the implementation – QuoteService doesn't change at all.
        QuoteService flat = new QuoteService(new FlatRateCalculator());
        IO.println(flat.quote(40));
    }
}
