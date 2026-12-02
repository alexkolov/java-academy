// One line declares the data – Java generates the rest.
public record Policy(String number, String holder, long monthlyPremiumCents) {

    // Compact constructor: validates (and may normalize) the values before the fields are set.
    public Policy {
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("Policy number is required");
        }
        if (monthlyPremiumCents < 0) {
            throw new IllegalArgumentException("Premium must not be negative: " + monthlyPremiumCents);
        }
        number = number.strip().toUpperCase();
    }

    // Records may have extra methods.
    public long yearlyPremiumCents() {
        return monthlyPremiumCents * 12;
    }
}
