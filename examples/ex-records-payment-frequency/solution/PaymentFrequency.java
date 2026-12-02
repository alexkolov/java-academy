public enum PaymentFrequency {
    MONTHLY(12, 5), QUARTERLY(4, 3), HALF_YEARLY(2, 2), YEARLY(1, 0);

    private final int paymentsPerYear;
    private final int surchargePercent;

    PaymentFrequency(int paymentsPerYear, int surchargePercent) {
        this.paymentsPerYear = paymentsPerYear;
        this.surchargePercent = surchargePercent;
    }

    public int paymentsPerYear() {
        return paymentsPerYear;
    }

    public int surchargePercent() {
        return surchargePercent;
    }

    public long installmentCents(long yearlyPremiumCents) {
        return yearlyPremiumCents * (100 + surchargePercent) / 100 / paymentsPerYear;
    }
}
