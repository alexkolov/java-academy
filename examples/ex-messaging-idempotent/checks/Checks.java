import java.math.BigDecimal;

final class Checks {
    static final String IBAN = "DE89370400440532013000";

    static void define(CheckKit t) {
        t.check("books-new", () -> {
            var ledger = new Ledger();
            var processed = new ProcessedMessages();
            var consumer = new PaymentConsumer(ledger, processed);
            boolean booked = consumer.handle(new PaymentMessage("msg-1", IBAN, new BigDecimal("250.00")));
            t.expectEquals(true, booked, "handle(...) for a new message");
            t.expectEquals(new BigDecimal("250.00"), ledger.balance(IBAN), "Balance after one payment of 250.00");
            t.expect(processed.contains("msg-1"),
                    "After a successful booking, record the message id with processed.markProcessed(...) – "
                            + "otherwise you can't recognise a redelivery later.");
        });
        t.check("ignores-duplicate", () -> {
            var ledger = new Ledger();
            var consumer = new PaymentConsumer(ledger, new ProcessedMessages());
            var message = new PaymentMessage("msg-1", IBAN, new BigDecimal("250.00"));
            consumer.handle(message);
            boolean second = consumer.handle(message);
            t.expectEquals(1, ledger.bookings(),
                    "Number of bookings after the same message arrived twice (check processed.contains(...) first)");
            t.expectEquals(false, second, "handle(...) for a redelivered message");
            t.expectEquals(new BigDecimal("250.00"), ledger.balance(IBAN), "Balance after a duplicate delivery");
        });
        t.check("different-ids", () -> {
            var ledger = new Ledger();
            var consumer = new PaymentConsumer(ledger, new ProcessedMessages());
            consumer.handle(new PaymentMessage("msg-1", IBAN, new BigDecimal("50.00")));
            boolean second = consumer.handle(new PaymentMessage("msg-2", IBAN, new BigDecimal("50.00")));
            t.expectEquals(true, second, "handle(...) for a second message with the same amount but a new id "
                    + "(deduplicate by message id, not by content)");
            t.expectEquals(new BigDecimal("100.00"), ledger.balance(IBAN), "Balance after two different payments of 50.00");
        });
        t.check("retry-after-failure", () -> {
            var ledger = new Ledger();
            var processed = new ProcessedMessages();
            var consumer = new PaymentConsumer(ledger, processed);
            var message = new PaymentMessage("msg-7", IBAN, new BigDecimal("80.00"));
            ledger.block(IBAN);
            try {
                consumer.handle(message);
                t.fail("When ledger.book(...) throws, let the exception propagate – the broker then redelivers the message.");
            } catch (IllegalStateException expected) {
                // the listener failed, the broker will redeliver
            }
            t.expect(!processed.contains("msg-7"),
                    "The booking failed, but msg-7 was marked as processed. Mark it only AFTER ledger.book(...) succeeded "
                            + "(in Spring: both in one transaction) – otherwise the redelivery is skipped and the money never arrives.");
            ledger.unblock(IBAN);
            boolean booked = consumer.handle(message);
            t.expectEquals(true, booked, "handle(...) for the redelivery after the account was unblocked");
            t.expectEquals(new BigDecimal("80.00"), ledger.balance(IBAN), "Balance after the successful redelivery");
        });
    }
}
