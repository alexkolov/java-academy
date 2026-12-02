// A chunk-oriented step, simulated in plain Java: read -> process -> write, one transaction per chunk.
// Try a different COMMIT_INTERVAL and watch how the number of commits changes.

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

record PolicyLine(String policyNumber, String status, BigDecimal premium) {}

record AdjustedPremium(String policyNumber, BigDecimal oldPremium, BigDecimal newPremium) {}

interface ItemReader<T> {
    T read();                       // returns null when the input is exhausted
}

interface ItemProcessor<I, O> {
    O process(I item);              // returns null to filter the item out
}

interface ItemWriter<T> {
    void write(List<T> chunk);
}

/** Reads a semicolon-separated file, like a FlatFileItemReader. */
class CsvPolicyReader implements ItemReader<PolicyLine> {
    private final Iterator<String> lines;

    CsvPolicyReader(String file) {
        this.lines = file.lines().skip(1).iterator();   // skip the header line
    }

    public PolicyLine read() {
        if (!lines.hasNext()) {
            return null;
        }
        String[] f = lines.next().split(";");
        return new PolicyLine(f[0], f[1], new BigDecimal(f[2]));
    }
}

/** Premium adjustment of 3.5 % for active policies; cancelled ones are filtered. */
class PremiumAdjustmentProcessor implements ItemProcessor<PolicyLine, AdjustedPremium> {
    private static final BigDecimal FACTOR = new BigDecimal("1.035");

    public AdjustedPremium process(PolicyLine line) {
        if (line.status().equals("CANCELLED")) {
            return null;
        }
        BigDecimal adjusted = line.premium().multiply(FACTOR).setScale(2, RoundingMode.HALF_EVEN);
        return new AdjustedPremium(line.policyNumber(), line.premium(), adjusted);
    }
}

/** Stands in for a JdbcBatchItemWriter: one batch update per chunk. */
class ConsoleWriter implements ItemWriter<AdjustedPremium> {
    public void write(List<AdjustedPremium> chunk) {
        for (AdjustedPremium p : chunk) {
            IO.println("    update policy " + p.policyNumber() + ": " + p.oldPremium() + " -> " + p.newPremium());
        }
    }
}

class Main {
    static final int COMMIT_INTERVAL = 3;

    static final String FILE = """
            policyNumber;status;premium
            KFZ-1001;ACTIVE;480.00
            KFZ-1002;ACTIVE;612.40
            KFZ-1003;CANCELLED;390.00
            KFZ-1004;ACTIVE;1020.00
            KFZ-1005;ACTIVE;233.10
            KFZ-1006;ACTIVE;799.99
            KFZ-1007;CANCELLED;515.00
            KFZ-1008;ACTIVE;150.00
            """;

    public static void main(String[] args) {
        ItemReader<PolicyLine> reader = new CsvPolicyReader(FILE);
        ItemProcessor<PolicyLine, AdjustedPremium> processor = new PremiumAdjustmentProcessor();
        ItemWriter<AdjustedPremium> writer = new ConsoleWriter();

        int read = 0, filtered = 0, written = 0, commits = 0;
        boolean exhausted = false;
        while (!exhausted) {
            IO.println("begin transaction");
            List<AdjustedPremium> chunk = new ArrayList<>();
            int readInChunk = 0;
            while (readInChunk < COMMIT_INTERVAL) {
                PolicyLine line = reader.read();
                if (line == null) {
                    exhausted = true;
                    break;
                }
                read++;
                readInChunk++;
                AdjustedPremium result = processor.process(line);
                if (result == null) {
                    filtered++;
                    IO.println("    filter " + line.policyNumber() + " (cancelled)");
                } else {
                    chunk.add(result);
                }
            }
            if (readInChunk == 0) {
                IO.println("nothing left to read – end of step");
                break;
            }
            writer.write(chunk);
            written += chunk.size();
            commits++;
            IO.println("commit #" + commits + "  (job repository saves: read=" + read + ", written=" + written + ")");
        }
        IO.println("\nread=" + read + " filtered=" + filtered + " written=" + written + " commits=" + commits);
    }
}
