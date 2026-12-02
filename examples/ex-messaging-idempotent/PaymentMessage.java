import java.math.BigDecimal;

/** A message from the "payments" queue. messageId is unique per message – a redelivery keeps it. */
public record PaymentMessage(String messageId, String iban, BigDecimal amount) {}
