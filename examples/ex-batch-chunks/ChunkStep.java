import java.util.ArrayList;
import java.util.List;

/**
 * A chunk-oriented step in plain Java: read -> process -> write, one "transaction" per chunk.
 */
public class ChunkStep {
    private final int commitInterval;
    private final int skipLimit;
    private final PremiumProcessor processor;
    private final PolicyWriter writer;

    public ChunkStep(int commitInterval, int skipLimit, PremiumProcessor processor, PolicyWriter writer) {
        this.commitInterval = commitInterval;
        this.skipLimit = skipLimit;
        this.processor = processor;
        this.writer = writer;
    }

    public StepResult execute(List<String> lines) {
        // TODO 1: work through the lines in chunks of commitInterval lines (the last chunk may be smaller).
        // TODO 2: a null from the processor filters the line – count it, don't write it.
        // TODO 3: an InvalidRecordException skips the line – count it and remember the line;
        //         when there are more skips than skipLimit, throw a SkipLimitExceededException.
        // TODO 4: at the end of each chunk, write its items (only if there are any) and count one commit.
        List<AdjustedPremium> items = new ArrayList<>();
        for (String line : lines) {
            items.add(processor.process(line));
        }
        writer.write(items);
        return new StepResult(lines.size(), 0, items.size(), 0, 1, List.of());
    }
}
