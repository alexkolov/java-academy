// What a listener container does around your @JmsListener / @RabbitListener method:
// take a message, convert the payload, call the listener, acknowledge on success –
// redeliver on failure and move a "poison message" to the dead-letter queue after N attempts.

import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Consumer;

record Message(String id, String body, int deliveryCount) {
    Message redelivered() {
        return new Message(id, body, deliveryCount + 1);
    }
}

record PaymentOrder(String iban, BigDecimal amount) {
    /** Stands in for the JSON message converter: "DE89...;250.00" -> PaymentOrder. */
    static PaymentOrder fromBody(String body) {
        String[] parts = body.split(";");
        try {
            return new PaymentOrder(parts[0], new BigDecimal(parts[1]));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("cannot convert amount '" + parts[1] + "'");
        }
    }
}

class ListenerContainer {
    private final Deque<Message> queue;
    private final List<Message> deadLetterQueue = new ArrayList<>();
    private final int maxDeliveries;

    ListenerContainer(Deque<Message> queue, int maxDeliveries) {
        this.queue = queue;
        this.maxDeliveries = maxDeliveries;
    }

    void run(Consumer<PaymentOrder> listener) {
        Message message;
        while ((message = queue.poll()) != null) {
            try {
                listener.accept(PaymentOrder.fromBody(message.body()));
                IO.println("  ack     " + message.id() + " (delivery " + message.deliveryCount() + ")");
            } catch (RuntimeException e) {
                IO.println("  FAILED  " + message.id() + " (delivery " + message.deliveryCount() + "): " + e.getMessage());
                if (message.deliveryCount() < maxDeliveries) {
                    queue.addFirst(message.redelivered());   // rollback: the broker delivers it again
                } else {
                    deadLetterQueue.add(message);            // give up – keep it for a human to inspect
                    IO.println("  -> moved " + message.id() + " to the dead-letter queue");
                }
            }
        }
    }

    List<Message> deadLetters() {
        return deadLetterQueue;
    }
}

class Main {
    public static void main(String[] args) {
        Deque<Message> queue = new ArrayDeque<>(List.of(
                new Message("m-1", "DE89370400440532013000;250.00", 1),
                new Message("m-2", "DE02120300000000202051;not-a-number", 1),   // poison message
                new Message("m-3", "DE44500105175407324931;99.90", 1)));

        var container = new ListenerContainer(queue, 3);
        container.run(order -> IO.println("  booked  " + order.amount() + " EUR to " + order.iban()));

        IO.println("Dead letters: " + container.deadLetters().stream().map(Message::id).toList());
    }
}
