final class Checks {
    static void define(CheckKit t) {
        t.check("fields", () -> {
            int[] payments = {12, 4, 2, 1};
            int[] surcharges = {5, 3, 2, 0};
            PaymentFrequency[] all = PaymentFrequency.values();
            t.expectEquals(4, all.length, "Number of constants");
            for (int i = 0; i < all.length; i++) {
                t.expectEquals(payments[i], all[i].paymentsPerYear(), all[i] + ".paymentsPerYear()");
                t.expectEquals(surcharges[i], all[i].surchargePercent(), all[i] + ".surchargePercent()");
            }
        });
        t.check("installment", () -> {
            t.expectEquals(10500L, PaymentFrequency.MONTHLY.installmentCents(120000), "MONTHLY.installmentCents(120000)");
            t.expectEquals(30900L, PaymentFrequency.QUARTERLY.installmentCents(120000), "QUARTERLY.installmentCents(120000)");
            t.expectEquals(61200L, PaymentFrequency.HALF_YEARLY.installmentCents(120000), "HALF_YEARLY.installmentCents(120000)");
            t.expectEquals(120000L, PaymentFrequency.YEARLY.installmentCents(120000), "YEARLY.installmentCents(120000)");
            t.expectEquals(4375L, PaymentFrequency.MONTHLY.installmentCents(50000), "MONTHLY.installmentCents(50000) – integer division rounds down");
        });
        t.check("label", () -> {
            t.expectEquals("monatlich", t.call("label", PaymentFrequency.MONTHLY), "label(MONTHLY)");
            t.expectEquals("vierteljährlich", t.call("label", PaymentFrequency.QUARTERLY), "label(QUARTERLY)");
            t.expectEquals("halbjährlich", t.call("label", PaymentFrequency.HALF_YEARLY), "label(HALF_YEARLY)");
            t.expectEquals("jährlich", t.call("label", PaymentFrequency.YEARLY), "label(YEARLY)");
        });
    }
}
