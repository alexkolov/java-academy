public class Main {

    static boolean canReportClaim(PolicyStatus status) {
        // A switch expression over an enum: the compiler checks that every constant is handled.
        return switch (status) {
            case ACTIVE -> true;
            case OFFERED, SUSPENDED, CANCELLED -> false;
        };
    }

    public static void main(String[] args) {
        for (PolicyStatus status : PolicyStatus.values()) {
            IO.println(status + " (#" + status.ordinal() + "): claims allowed? " + canReportClaim(status));
        }

        PolicyStatus fromDatabase = PolicyStatus.valueOf("ACTIVE");   // text -> constant
        IO.println("Same constant? " + (fromDatabase == PolicyStatus.ACTIVE));

        long yearly = 120000;   // 1,200.00 EUR
        for (PaymentFrequency frequency : PaymentFrequency.values()) {
            IO.println(frequency + ": " + frequency.paymentsPerYear() + " x "
                    + frequency.installmentCents(yearly) + " cents");
        }
    }
}
