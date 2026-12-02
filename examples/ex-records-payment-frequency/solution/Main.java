public class Main {

    static String label(PaymentFrequency frequency) {
        return switch (frequency) {
            case MONTHLY -> "monatlich";
            case QUARTERLY -> "vierteljährlich";
            case HALF_YEARLY -> "halbjährlich";
            case YEARLY -> "jährlich";
        };
    }

    public static void main(String[] args) {
        long yearly = 120000;   // 1,200.00 EUR
        for (PaymentFrequency frequency : PaymentFrequency.values()) {
            IO.println(label(frequency) + ": " + frequency.paymentsPerYear() + " x "
                    + frequency.installmentCents(yearly) + " cents");
        }
    }
}
