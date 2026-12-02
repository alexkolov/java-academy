public enum PaymentFrequency {
    // TODO 1: give each constant its values: payments per year and surcharge in percent.
    //         MONTHLY 12 and 5, QUARTERLY 4 and 3, HALF_YEARLY 2 and 2, YEARLY 1 and 0.
    MONTHLY, QUARTERLY, HALF_YEARLY, YEARLY;

    // TODO 2: add two private final int fields and a constructor that sets them.

    public int paymentsPerYear() {
        return 0;   // TODO 3
    }

    public int surchargePercent() {
        return 0;   // TODO 3
    }

    // TODO 4: one installment = yearly premium plus surcharge, divided by the number of payments.
    //         Calculate with long and integer division: yearly * (100 + surcharge) / 100 / payments.
    public long installmentCents(long yearlyPremiumCents) {
        return 0;
    }
}
