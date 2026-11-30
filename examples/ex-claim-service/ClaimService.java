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
        // TODO 1: load the policy with policies.findById(policyNumber);
        //         not found -> throw new ClaimException("No policy with number " + policyNumber)
        // TODO 2: policy not active -> throw new ClaimException("Policy " + policyNumber + " is not active")
        // TODO 3: amount zero or negative -> throw new ClaimException("Amount must be positive")
        // TODO 4: damageDate before coverageStart or after coverageEnd
        //         -> throw new ClaimException("Damage date is outside the coverage period")
        // TODO 5: status IN_REVIEW if amount > REVIEW_LIMIT, otherwise OPEN
        // TODO 6: create the Claim with claims.nextId(), save it with claims.save(...) and return it
        return null;
    }
}
