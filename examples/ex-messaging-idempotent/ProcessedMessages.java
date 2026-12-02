import java.util.HashSet;
import java.util.Set;

/** Stands in for a table processed_message(message_id PRIMARY KEY). */
public class ProcessedMessages {
    private final Set<String> ids = new HashSet<>();

    public boolean contains(String messageId) {
        return ids.contains(messageId);
    }

    public void markProcessed(String messageId) {
        if (!ids.add(messageId)) {
            throw new IllegalStateException("Duplicate key: " + messageId);   // like a unique constraint
        }
    }

    public int size() {
        return ids.size();
    }
}
