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
        int read = 0, filtered = 0, written = 0, commits = 0;
        List<String> skipped = new ArrayList<>();

        for (int start = 0; start < lines.size(); start += commitInterval) {
            List<String> chunkLines = lines.subList(start, Math.min(start + commitInterval, lines.size()));
            List<AdjustedPremium> items = new ArrayList<>();
            for (String line : chunkLines) {
                read++;
                try {
                    AdjustedPremium item = processor.process(line);
                    if (item == null) {
                        filtered++;
                    } else {
                        items.add(item);
                    }
                } catch (InvalidRecordException e) {
                    skipped.add(line);
                    if (skipped.size() > skipLimit) {
                        throw new SkipLimitExceededException(skipLimit);   // this chunk is rolled back
                    }
                }
            }
            if (!items.isEmpty()) {
                writer.write(items);
                written += items.size();
            }
            commits++;
        }
        return new StepResult(read, filtered, written, skipped.size(), commits, List.copyOf(skipped));
    }
}
