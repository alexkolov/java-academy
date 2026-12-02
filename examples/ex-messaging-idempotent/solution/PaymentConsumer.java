/**
 * Listens on the "payments" queue. The broker delivers at least once, so the same message
 * may arrive twice – the customer must still be credited only once.
 */
public class PaymentConsumer {
    private final Ledger ledger;
    private final ProcessedMessages processed;

    public PaymentConsumer(Ledger ledger, ProcessedMessages processed) {
        this.ledger = ledger;
        this.processed = processed;
    }

    /**
     * Handles one message. Returns true if the payment was booked now,
     * false if the message had already been processed (a duplicate).
     */
    public boolean handle(PaymentMessage message) {
        if (processed.contains(message.messageId())) {
            return false;                                 // duplicate – already booked
        }
        // In a real application both lines run in ONE database transaction (@Transactional).
        ledger.book(message.iban(), message.amount());   // throws -> nothing is marked, a redelivery retries
        processed.markProcessed(message.messageId());
        return true;
    }
}
