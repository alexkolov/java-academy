// Partitioning, simulated in plain Java: a Partitioner splits the key range into independent slices,
// each slice runs as its own worker step on a thread pool, and the manager step collects the results.
// Change GRID_SIZE – the total stays the same, only the split changes.

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** What Spring Batch keeps in each partition's ExecutionContext: here, a range of contract ids. */
record Partition(String name, long minId, long maxId) {}

record PartitionResult(String name, long minId, long maxId, int contracts, BigDecimal premiumTotal) {}

class Main {
    static final long FIRST_ID = 100_001;
    static final long LAST_ID = 100_960;
    static final int GRID_SIZE = 4;

    /** Like a Partitioner: Map<String, ExecutionContext> partition(int gridSize). */
    static Map<String, Partition> partition(int gridSize) {
        Map<String, Partition> partitions = new LinkedHashMap<>();
        long size = (LAST_ID - FIRST_ID + gridSize) / gridSize;   // round up
        for (int i = 0; i < gridSize; i++) {
            long min = FIRST_ID + i * size;
            long max = Math.min(min + size - 1, LAST_ID);
            if (min <= max) {
                String name = "premiumStep:partition" + i;
                partitions.put(name, new Partition(name, min, max));
            }
        }
        return partitions;
    }

    /** Stand-in for reading a contract's annual premium from the database (deterministic). */
    static BigDecimal premiumOf(long contractId) {
        return BigDecimal.valueOf(20_000 + (contractId * 37) % 90_000, 2);   // 200.00 … 1099.99
    }

    /** The worker step: processes only the ids of its own partition. */
    static PartitionResult work(Partition p) {
        BigDecimal total = BigDecimal.ZERO;
        int count = 0;
        for (long id = p.minId(); id <= p.maxId(); id++) {
            total = total.add(premiumOf(id));
            count++;
        }
        return new PartitionResult(p.name(), p.minId(), p.maxId(), count, total);
    }

    public static void main(String[] args) throws Exception {
        Map<String, Partition> partitions = partition(GRID_SIZE);

        List<Future<PartitionResult>> futures = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(GRID_SIZE)) {
            for (Partition p : partitions.values()) {
                futures.add(pool.submit(() -> work(p)));
            }
        }   // close() waits until every worker has finished

        BigDecimal total = BigDecimal.ZERO;
        for (Future<PartitionResult> f : futures) {
            PartitionResult r = f.get();
            IO.println(r.name() + "  ids " + r.minId() + "–" + r.maxId() + ": "
                    + r.contracts() + " contracts, premiums " + r.premiumTotal() + " EUR");
            total = total.add(r.premiumTotal());
        }

        BigDecimal check = work(new Partition("single", FIRST_ID, LAST_ID)).premiumTotal();
        IO.println("\nmanager step: total " + total + " EUR (single-threaded: " + check + " EUR)");
    }
}
