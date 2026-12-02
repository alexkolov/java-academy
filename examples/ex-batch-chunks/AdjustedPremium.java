import java.math.BigDecimal;

/** The output of the processor: a policy with its new annual premium. */
public record AdjustedPremium(String policyNumber, BigDecimal newPremium) {}
