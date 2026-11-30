import java.math.BigDecimal;

/** The request DTO for POST /policies – the client does not choose the number. */
record PolicyRequest(String holder, BigDecimal yearlyPremium) {}
