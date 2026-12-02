// What @Cacheable, @CacheEvict and a time-to-live do – simulated with a map.
// The clock is fake, so you can "wait" ten minutes without waiting.

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

class FakeClock {
    private Instant now = Instant.parse("2026-03-02T08:00:00Z");

    Instant now() {
        return now;
    }

    void advance(Duration duration) {
        now = now.plus(duration);
    }
}

class TtlCache<K, V> {
    private record Entry<V>(V value, Instant expiresAt) {}

    private final Map<K, Entry<V>> entries = new HashMap<>();
    private final Duration timeToLive;
    private final FakeClock clock;

    TtlCache(Duration timeToLive, FakeClock clock) {
        this.timeToLive = timeToLive;
        this.clock = clock;
    }

    /** Like @Cacheable: return the cached value or call the loader and remember the result. */
    V get(K key, Function<K, V> loader) {
        Entry<V> entry = entries.get(key);
        if (entry != null && clock.now().isBefore(entry.expiresAt())) {
            IO.println("  cache hit  " + key);
            return entry.value();
        }
        IO.println("  cache miss " + key);
        V value = loader.apply(key);
        entries.put(key, new Entry<>(value, clock.now().plus(timeToLive)));
        return value;
    }

    /** Like @CacheEvict: forget one key. */
    void evict(K key) {
        entries.remove(key);
    }
}

/** The slow part: in reality a database query or a call to the tariff system. */
class TariffRepository {
    private final Map<String, BigDecimal> rates = new HashMap<>(Map.of(
            "KFZ-BASIS", new BigDecimal("312.40"),
            "HAFTPFLICHT", new BigDecimal("64.90")));
    int queries;

    BigDecimal load(String tariff) {
        queries++;
        IO.println("    SELECT rate FROM tariff WHERE code = '" + tariff + "'");
        return rates.get(tariff);
    }

    void update(String tariff, BigDecimal rate) {
        rates.put(tariff, rate);
    }
}

class Main {
    public static void main(String[] args) {
        var clock = new FakeClock();
        var repository = new TariffRepository();
        var cache = new TtlCache<String, BigDecimal>(Duration.ofMinutes(10), clock);

        IO.println("Three quotes in a row:");
        for (int i = 0; i < 3; i++) {
            IO.println("  rate = " + cache.get("KFZ-BASIS", repository::load));
        }

        IO.println("New rate in the database, without eviction:");
        repository.update("KFZ-BASIS", new BigDecimal("329.00"));
        IO.println("  rate = " + cache.get("KFZ-BASIS", repository::load) + "   <- stale!");

        IO.println("After evicting the key:");
        cache.evict("KFZ-BASIS");
        IO.println("  rate = " + cache.get("KFZ-BASIS", repository::load));

        IO.println("Eleven minutes later (TTL is 10 minutes):");
        clock.advance(Duration.ofMinutes(11));
        IO.println("  rate = " + cache.get("KFZ-BASIS", repository::load));

        IO.println("Database queries: " + repository.queries + " for 6 lookups");
    }
}
