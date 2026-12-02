void main() {
    Map<String, Integer> tariffs = Map.of("CAR-BASIC", 480, "CAR-PLUS", 720, "HOME", 210);
    IO.println("CAR-PLUS: " + premiumFor(tariffs, "CAR-PLUS"));
    IO.println("TRAVEL: " + premiumFor(tariffs, "TRAVEL"));

    List<String> claims = List.of("water", "theft", "water", "fire", "water");
    Map<String, Integer> counts = countByType(claims);
    IO.println("Counts: " + counts);
    IO.println("Most frequent: " + mostFrequent(counts));
}

// TODO: return the premium for the tariff code, or 0 if the code is unknown.
int premiumFor(Map<String, Integer> tariffs, String code) {
    return tariffs.get(code);
}

// TODO: count how often each claim type occurs, e.g. [water, fire, water] -> {water=2, fire=1}.
//       Hint: Map<String, Integer> counts = new HashMap<>(); then put + getOrDefault in a loop.
Map<String, Integer> countByType(List<String> claimTypes) {
    return new HashMap<>();
}

// TODO: return the key with the highest value, e.g. {water=3, fire=1} -> "water".
//       Return "" for an empty map. Hint: loop over counts.entrySet() and remember the best entry.
String mostFrequent(Map<String, Integer> counts) {
    return "";
}
