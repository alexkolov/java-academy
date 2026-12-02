// Record: plain, immutable data – e.g. what a customer sends in a claim form.
public record ClaimReport(String policyNumber, String description, long amountCents) {

    public ClaimReport {
        if (amountCents <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }
}
