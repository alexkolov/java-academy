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
        // TODO 1: if the message id was already processed, return false without booking.
        // TODO 2: book the payment and record the message id – in the right order, so that
        //         a failed booking can be retried when the broker redelivers the message.
        ledger.book(message.iban(), message.amount());
        return true;
    }
}
