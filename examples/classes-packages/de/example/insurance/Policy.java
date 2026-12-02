package de.example.insurance;

public class Policy {
    private static int created = 0;          // static: ONE counter shared by all policies

    private final String number;              // instance field: one per policy
    private final long premiumCents;

    public Policy(long premiumCents) {
        created++;
        this.number = "P-" + (1000 + created);
        this.premiumCents = Math.max(premiumCents, PremiumRules.MINIMUM_PREMIUM_CENTS);
    }

    public static int created() {
        return created;
    }

    public String number() {
        return number;
    }

    public long premiumCents() {
        return premiumCents;
    }
}
