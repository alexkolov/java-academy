// The dual-write problem and the transactional outbox, simulated in memory.
// "Database" = a list of payments + an outbox table, committed together.
// "Broker" = a list of sent messages. A crash can happen between the two systems.

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

record Payment(String id, String iban, BigDecimal amount) {}

record OutboxEntry(long id, String topic, String payload) {}

class Database {
    final List<Payment> payments = new ArrayList<>();
    final List<OutboxEntry> outbox = new ArrayList<>();
    private long nextOutboxId = 1;

    /** One local transaction: both lists change together or not at all. */
    void commit(Payment payment, String topic, String payload) {
        payments.add(payment);
        if (topic != null) {
            outbox.add(new OutboxEntry(nextOutboxId++, topic, payload));
        }
    }
}

class Broker {
    final List<String> sent = new ArrayList<>();

    void send(String topic, String payload) {
        sent.add(topic + " <- " + payload);
    }
}

class Main {
    static void naive(Database db, Broker broker, Payment payment, boolean crashAfterCommit) {
        db.commit(payment, null, null);                     // 1st write: database
        if (crashAfterCommit) {
            IO.println("  ** crash after the DB commit **");
            return;                                          // the message is never sent
        }
        broker.send("payments", "PaymentBooked " + payment.id());   // 2nd write: broker
    }

    static void withOutbox(Database db, Payment payment, boolean crashAfterCommit) {
        db.commit(payment, "payments", "PaymentBooked " + payment.id());   // ONE write
        if (crashAfterCommit) {
            IO.println("  ** crash after the DB commit **");
        }
    }

    /** Runs periodically (or is replaced by CDC/Debezium): sends what is in the outbox, then deletes it. */
    static void relay(Database db, Broker broker) {
        for (OutboxEntry entry : List.copyOf(db.outbox)) {
            broker.send(entry.topic(), entry.payload());
            db.outbox.remove(entry);   // crash before this line -> sent again later: at-least-once!
        }
    }

    public static void main(String[] args) {
        IO.println("Naive dual write:");
        var db1 = new Database();
        var broker1 = new Broker();
        naive(db1, broker1, new Payment("P-1", "DE89370400440532013000", new BigDecimal("250.00")), false);
        naive(db1, broker1, new Payment("P-2", "DE02120300000000202051", new BigDecimal("99.90")), true);
        IO.println("  payments in DB: " + db1.payments.size() + ", messages sent: " + broker1.sent);

        IO.println("Transactional outbox:");
        var db2 = new Database();
        var broker2 = new Broker();
        withOutbox(db2, new Payment("P-1", "DE89370400440532013000", new BigDecimal("250.00")), false);
        withOutbox(db2, new Payment("P-2", "DE02120300000000202051", new BigDecimal("99.90")), true);
        IO.println("  application restarted, relay runs ...");
        relay(db2, broker2);
        IO.println("  payments in DB: " + db2.payments.size() + ", messages sent: " + broker2.sent);
        IO.println("  outbox left: " + db2.outbox.size());
    }
}
