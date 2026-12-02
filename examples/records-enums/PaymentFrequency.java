// An enum with fields, a constructor and methods.
public enum PaymentFrequency {
    MONTHLY(12, 5),        // calls the constructor: 12 payments, 5 % surcharge
    QUARTERLY(4, 3),
    YEARLY(1, 0);

    private final int paymentsPerYear;
    private final int surchargePercent;

    PaymentFrequency(int paymentsPerYear, int surchargePercent) {
        this.paymentsPerYear = paymentsPerYear;
        this.surchargePercent = surchargePercent;
    }

    public int paymentsPerYear() {
        return paymentsPerYear;
    }

    public long installmentCents(long yearlyPremiumCents) {
        return yearlyPremiumCents * (100 + surchargePercent) / 100 / paymentsPerYear;
    }
}
