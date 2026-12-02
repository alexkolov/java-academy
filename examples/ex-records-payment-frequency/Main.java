public class Main {

    // TODO 5: return the German label for the letter to the customer with a switch expression:
    //         MONTHLY "monatlich", QUARTERLY "vierteljährlich", HALF_YEARLY "halbjährlich", YEARLY "jährlich".
    static String label(PaymentFrequency frequency) {
        return frequency.name();
    }

    public static void main(String[] args) {
        long yearly = 120000;   // 1,200.00 EUR
        for (PaymentFrequency frequency : PaymentFrequency.values()) {
            IO.println(label(frequency) + ": " + frequency.paymentsPerYear() + " x "
                    + frequency.installmentCents(yearly) + " cents");
        }
    }
}
