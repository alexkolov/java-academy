import java.math.BigDecimal;
import java.time.LocalDate;

/** Service (@Service in Spring): the business rules for reporting a claim. */
class ClaimService {
    static final BigDecimal REVIEW_LIMIT = new BigDecimal("10000");

    private final PolicyRepository policies;
    private final ClaimRepository claims;

    ClaimService(PolicyRepository policies, ClaimRepository claims) {
        this.policies = policies;
        this.claims = claims;
    }

    Claim report(String policyNumber, LocalDate damageDate, BigDecimal amount) {
        Policy policy = policies.findById(policyNumber)
                .orElseThrow(() -> new ClaimException("No policy with number " + policyNumber));
        if (!policy.active()) {
            throw new ClaimException("Policy " + policyNumber + " is not active");
        }
        if (amount.signum() <= 0) {
            throw new ClaimException("Amount must be positive");
        }
        if (damageDate.isBefore(policy.coverageStart()) || damageDate.isAfter(policy.coverageEnd())) {
            throw new ClaimException("Damage date is outside the coverage period");
        }
        ClaimStatus status = amount.compareTo(REVIEW_LIMIT) > 0 ? ClaimStatus.IN_REVIEW : ClaimStatus.OPEN;
        return claims.save(new Claim(claims.nextId(), policyNumber, damageDate, amount, status));
    }
}
