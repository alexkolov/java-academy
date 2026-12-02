import java.util.List;
import java.util.Map;

final class Checks {
    static void define(CheckKit t) {
        Map<String, Integer> tariffs = Map.of("CAR-BASIC", 480, "CAR-PLUS", 720, "HOME", 210);
        t.check("premium-known", () -> {
            t.expectEquals(720, t.call("premiumFor", tariffs, "CAR-PLUS"), "premiumFor(tariffs, \"CAR-PLUS\")");
            t.expectEquals(210, t.call("premiumFor", tariffs, "HOME"), "premiumFor(tariffs, \"HOME\")");
        });
        t.check("premium-unknown", () -> {
            t.expectEquals(0, t.call("premiumFor", tariffs, "TRAVEL"),
                "premiumFor(tariffs, \"TRAVEL\") – get returns null for unknown keys; try getOrDefault");
        });
        t.check("count", () -> {
            t.expectEquals(Map.of("water", 3, "theft", 1, "fire", 1),
                t.call("countByType", List.of("water", "theft", "water", "fire", "water")),
                "countByType([water, theft, water, fire, water])");
            t.expectEquals(Map.of(), t.call("countByType", List.of()), "countByType([])");
        });
        t.check("most-frequent", () -> {
            t.expectEquals("water", t.call("mostFrequent", Map.of("water", 3, "theft", 1, "fire", 1)), "mostFrequent({water=3, theft=1, fire=1})");
            t.expectEquals("storm", t.call("mostFrequent", Map.of("water", 2, "storm", 7)), "mostFrequent({water=2, storm=7})");
            t.expectEquals("", t.call("mostFrequent", Map.of()), "mostFrequent({}) – an empty map");
        });
    }
}
