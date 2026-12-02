// A tiny in-memory "broker" with a queue (point-to-point) and a topic (publish/subscribe).
// Real brokers (IBM MQ, Artemis, RabbitMQ, Kafka) store messages durably and run on their own servers –
// the delivery rules shown here are the same.

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Consumer;

record ClaimReported(String claimId, String policyNumber, BigDecimal amount) {}

/** Point-to-point: every message goes to exactly ONE of the consumers. */
class MessageQueue<T> {
    private final BlockingQueue<T> messages = new LinkedBlockingQueue<>();
    private final List<Consumer<T>> consumers = new ArrayList<>();
    private int next;

    void send(T message) {
        messages.add(message);                  // stored – no consumer needs to be online
    }

    void addConsumer(Consumer<T> consumer) {
        consumers.add(consumer);
    }

    int depth() {
        return messages.size();
    }

    /** The broker hands out waiting messages, round robin over the consumers. */
    void dispatch() {
        T message;
        while (!consumers.isEmpty() && (message = messages.poll()) != null) {
            consumers.get(next++ % consumers.size()).accept(message);
        }
    }
}

/** Publish/subscribe: every subscriber gets its OWN copy of every message. */
class Topic<T> {
    private final List<Consumer<T>> subscribers = new ArrayList<>();

    void subscribe(Consumer<T> subscriber) {
        subscribers.add(subscriber);
    }

    void publish(T message) {
        subscribers.forEach(subscriber -> subscriber.accept(message));
    }
}

class Main {
    public static void main(String[] args) {
        List<ClaimReported> claims = List.of(
                new ClaimReported("CL-1", "KFZ-100", new BigDecimal("1200.00")),
                new ClaimReported("CL-2", "HR-200", new BigDecimal("350.50")),
                new ClaimReported("CL-3", "KFZ-101", new BigDecimal("8900.00")),
                new ClaimReported("CL-4", "HR-201", new BigDecimal("79.99")));

        IO.println("== Queue: claims intake ==");
        var intake = new MessageQueue<ClaimReported>();
        claims.forEach(intake::send);
        IO.println("Portal sent " + claims.size() + " claims and is done. Waiting in the queue: " + intake.depth());

        // The claims workers start later (night shift, restart, deployment) – nothing is lost.
        intake.addConsumer(c -> IO.println("  worker-A handles " + c.claimId()));
        intake.addConsumer(c -> IO.println("  worker-B handles " + c.claimId()));
        intake.dispatch();
        IO.println("Waiting in the queue: " + intake.depth());

        IO.println();
        IO.println("== Topic: claim events ==");
        var events = new Topic<ClaimReported>();
        events.subscribe(c -> IO.println("  [fraud]      check " + c.claimId()));
        events.subscribe(c -> IO.println("  [reserves]   reserve " + c.amount() + " EUR for " + c.claimId()));
        events.subscribe(c -> IO.println("  [statistics] count claim on " + c.policyNumber()));
        events.publish(claims.get(2));
    }
}
