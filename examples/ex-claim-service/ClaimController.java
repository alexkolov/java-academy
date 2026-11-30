import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/** Controller (@Controller in Spring): already done – thin, it only translates. */
class ClaimController {
    private final ClaimService claimService;

    ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    // POST /claims
    String report(String policyNumber, LocalDate damageDate, BigDecimal amount, Map<String, Object> model) {
        try {
            Claim claim = claimService.report(policyNumber, damageDate, amount);
            return "redirect:/claims/" + claim.id();
        } catch (ClaimException e) {
            model.put("error", e.getMessage());
            return "claim-form";
        }
    }
}
