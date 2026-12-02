// Class: an object with an identity, state that changes over time, and rules for those changes.
public class Claim {
    private final String id;
    private final ClaimReport report;
    private ClaimStatus status = ClaimStatus.REPORTED;

    Claim(String id, ClaimReport report) {
        this.id = id;
        this.report = report;
    }

    void startReview() {
        requireStatus(ClaimStatus.REPORTED);
        status = ClaimStatus.IN_REVIEW;
    }

    void decide(boolean approved) {
        requireStatus(ClaimStatus.IN_REVIEW);
        status = approved ? ClaimStatus.APPROVED : ClaimStatus.REJECTED;
    }

    private void requireStatus(ClaimStatus expected) {
        if (status != expected) {
            throw new IllegalStateException("Claim " + id + " is " + status + ", expected " + expected);
        }
    }

    @Override
    public String toString() {
        return "Claim " + id + " for " + report.policyNumber() + " (" + report.amountCents() + " cents): " + status;
    }
}
