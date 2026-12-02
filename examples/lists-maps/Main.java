void main() {
    // A tariff table: tariff code (key) -> yearly premium in EUR (value).
    Map<String, Integer> tariffs = Map.of(
        "CAR-BASIC", 480,
        "CAR-PLUS", 720,
        "HOME", 210
    );
    IO.println("CAR-PLUS costs " + tariffs.get("CAR-PLUS"));
    IO.println("TRAVEL costs " + tariffs.get("TRAVEL"));                 // null – no such key
    IO.println("TRAVEL costs " + tariffs.getOrDefault("TRAVEL", 0));
    IO.println("Has HOME? " + tariffs.containsKey("HOME"));

    // Counting: how many claims per type?
    List<String> claimTypes = List.of("water", "theft", "water", "fire", "water", "theft");
    Map<String, Integer> counts = new TreeMap<>();     // a TreeMap keeps the keys sorted
    for (String type : claimTypes) {
        counts.put(type, counts.getOrDefault(type, 0) + 1);
    }
    IO.println(counts);

    // Iterating: every entry has a key and a value.
    for (Map.Entry<String, Integer> entry : counts.entrySet()) {
        IO.println(entry.getKey() + ": " + entry.getValue() + " claim(s)");
    }

    // put on an existing key replaces the value.
    Map<String, Integer> limits = new HashMap<>();
    limits.put("POL-1001", 5000);
    limits.put("POL-1001", 8000);
    IO.println("Limit POL-1001: " + limits.get("POL-1001") + ", entries: " + limits.size());
}
