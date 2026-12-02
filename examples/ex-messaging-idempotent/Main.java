import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        var ledger = new Ledger();
        var consumer = new PaymentConsumer(ledger, new ProcessedMessages());
        var payment = new PaymentMessage("msg-1", "DE89370400440532013000", new BigDecimal("250.00"));

        IO.println("first delivery: booked = " + consumer.handle(payment));
        IO.println("redelivery:     booked = " + consumer.handle(payment));   // the broker sent it again
        IO.println("balance: " + ledger.balance(payment.iban()) + " EUR (expected 250.00)");
    }
}
