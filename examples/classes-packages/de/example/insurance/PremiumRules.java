package de.example.insurance;

// A utility class: only static members, no objects needed.
public final class PremiumRules {
    public static final long MINIMUM_PREMIUM_CENTS = 500;     // a constant: static + final
    public static final int INSURANCE_TAX_PERCENT = 19;

    private PremiumRules() {
        // private constructor: nobody should create PremiumRules objects
    }

    public static long withTax(long premiumCents) {
        return premiumCents + premiumCents * INSURANCE_TAX_PERCENT / 100;
    }
}
