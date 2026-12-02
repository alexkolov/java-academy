// A tiny event bus – the idea behind Spring's ApplicationEventPublisher,
// @EventListener (runs immediately, inside the transaction) and
// @TransactionalEventListener(phase = AFTER_COMMIT) (runs only after a commit).

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

record PolicyIssued(String policyNumber, String holder, BigDecimal premium) {}

class EventBus {
    private final List<Consumer<Object>> listeners = new ArrayList<>();
    private final List<Consumer<Object>> afterCommitListeners = new ArrayList<>();
    private final List<Object> pending = new ArrayList<>();
    private boolean inTransaction;

    <E> void listen(Class<E> type, Consumer<E> listener) {
        listeners.add(event -> { if (type.isInstance(event)) listener.accept(type.cast(event)); });
    }

    <E> void listenAfterCommit(Class<E> type, Consumer<E> listener) {
        afterCommitListeners.add(event -> { if (type.isInstance(event)) listener.accept(type.cast(event)); });
    }

    void publish(Object event) {
        listeners.forEach(listener -> listener.accept(event));   // synchronous, same thread
        if (inTransaction) {
            pending.add(event);                                  // kept until commit
        }
    }

    void inTransaction(Runnable work) {
        inTransaction = true;
        try {
            work.run();
            IO.println("  COMMIT");
            pending.forEach(event -> afterCommitListeners.forEach(listener -> listener.accept(event)));
        } catch (RuntimeException e) {
            IO.println("  ROLLBACK (" + e.getMessage() + ")");
        } finally {
            pending.clear();
            inTransaction = false;
        }
    }
}

/** Knows nothing about letters or accounting – it only announces what happened. */
class PolicyService {
    private final EventBus events;
    private int next = 1;

    PolicyService(EventBus events) {
        this.events = events;
    }

    void issue(String holder, BigDecimal premium) {
        String number = "KFZ-" + next++;
        IO.println("  saving policy " + number);
        events.publish(new PolicyIssued(number, holder, premium));
        if (premium.signum() <= 0) {
            throw new IllegalArgumentException("premium must be positive");   // happens after publishing!
        }
    }
}

class Main {
    public static void main(String[] args) {
        var events = new EventBus();
        events.listen(PolicyIssued.class,
                e -> IO.println("  [accounting] book premium " + e.premium() + " for " + e.policyNumber()));
        events.listenAfterCommit(PolicyIssued.class,
                e -> IO.println("  [letters] send welcome letter to " + e.holder()));

        var service = new PolicyService(events);

        IO.println("Issue policy for Ada:");
        events.inTransaction(() -> service.issue("Ada", new BigDecimal("389.90")));

        IO.println("Issue policy for Ben:");
        events.inTransaction(() -> service.issue("Ben", BigDecimal.ZERO));
    }
}
