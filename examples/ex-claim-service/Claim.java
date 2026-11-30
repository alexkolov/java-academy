import java.math.BigDecimal;
import java.time.LocalDate;

/** Domain: a reported claim. */
record Claim(String id, String policyNumber, LocalDate damageDate, BigDecimal amount, ClaimStatus status) {}
