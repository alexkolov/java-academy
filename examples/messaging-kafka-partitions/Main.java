// A Kafka topic in miniature: partitions are append-only logs, the key picks the partition,
// every consumer group keeps its own offsets – and messages stay after they were read.

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

record KafkaRecord(String key, String value) {}

class KafkaTopic {
    private final List<List<KafkaRecord>> partitions = new ArrayList<>();

    KafkaTopic(int partitionCount) {
        for (int i = 0; i < partitionCount; i++) {
            partitions.add(new ArrayList<>());
        }
    }

    /** Same key -> same partition -> order is kept per key. (Kafka hashes with murmur2.) */
    int send(String key, String value) {
        int partition = Math.floorMod(key.hashCode(), partitions.size());
        partitions.get(partition).add(new KafkaRecord(key, value));
        return partition;
    }

    int partitionCount() {
        return partitions.size();
    }

    List<KafkaRecord> read(int partition, long fromOffset) {
        List<KafkaRecord> log = partitions.get(partition);
        return log.subList((int) fromOffset, log.size());
    }
}

class ConsumerGroup {
    private final String name;
    private final Map<Integer, Long> committedOffsets = new HashMap<>();

    ConsumerGroup(String name) {
        this.name = name;
    }

    /** consumers.get(i) owns the partitions i, i + n, i + 2n, ... – each partition has ONE owner in the group. */
    void poll(KafkaTopic topic, List<String> consumers) {
        IO.println("Group '" + name + "' with " + consumers.size() + " consumer(s):");
        for (int p = 0; p < topic.partitionCount(); p++) {
            String consumer = consumers.get(p % consumers.size());
            long offset = committedOffsets.getOrDefault(p, 0L);
            for (KafkaRecord record : topic.read(p, offset)) {
                IO.println("  " + consumer + " p" + p + "@" + offset + "  " + record.key() + ": " + record.value());
                offset++;
            }
            committedOffsets.put(p, offset);   // commit: "I have processed everything before this offset"
        }
    }
}

class Main {
    public static void main(String[] args) {
        var topic = new KafkaTopic(3);
        // key = contract number: all events of one contract land in the same partition, in order
        topic.send("KFZ-100", "PolicyIssued premium=" + new BigDecimal("389.90"));
        topic.send("HR-200", "PolicyIssued premium=" + new BigDecimal("120.00"));
        topic.send("KFZ-100", "AddressChanged");
        topic.send("LV-300", "PolicyIssued premium=" + new BigDecimal("75.00"));
        topic.send("KFZ-100", "PolicyCancelled");
        topic.send("HR-200", "ClaimReported 350.50");

        var billing = new ConsumerGroup("billing");
        billing.poll(topic, List.of("billing-1", "billing-2"));

        IO.println("New events arrive ...");
        topic.send("HR-200", "PremiumAdjusted");
        billing.poll(topic, List.of("billing-1", "billing-2"));   // only the new record

        // A new group starts at offset 0 and replays the whole history – the messages were not deleted.
        new ConsumerGroup("data-warehouse").poll(topic, List.of("dwh-1"));
    }
}
