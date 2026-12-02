import java.util.ArrayList;
import java.util.List;

/** Stands in for a JdbcBatchItemWriter: every call to write(...) is one committed chunk. */
public class PolicyWriter {
    private final List<List<AdjustedPremium>> chunks = new ArrayList<>();

    public void write(List<AdjustedPremium> chunk) {
        if (chunk.isEmpty()) {
            throw new IllegalArgumentException(
                    "write(...) was called with an empty chunk – only call the writer when the chunk has items.");
        }
        if (chunk.contains(null)) {
            throw new IllegalArgumentException(
                    "The chunk contains null – a null from the processor means: filter this line, don't write it.");
        }
        chunks.add(List.copyOf(chunk));
    }

    /** The sizes of the chunks written so far, e.g. [3, 3, 1]. */
    public List<Integer> chunkSizes() {
        return chunks.stream().map(List::size).toList();
    }

    /** All items written so far, in order. */
    public List<AdjustedPremium> written() {
        return chunks.stream().flatMap(List::stream).toList();
    }
}
