import java.math.BigDecimal;

/** The response DTO: what clients see of a policy. */
record Policy(String number, String holder, BigDecimal yearlyPremium) {}
