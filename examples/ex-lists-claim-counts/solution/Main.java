void main() {
    Map<String, Integer> tariffs = Map.of("CAR-BASIC", 480, "CAR-PLUS", 720, "HOME", 210);
    IO.println("CAR-PLUS: " + premiumFor(tariffs, "CAR-PLUS"));
    IO.println("TRAVEL: " + premiumFor(tariffs, "TRAVEL"));

    List<String> claims = List.of("water", "theft", "water", "fire", "water");
    Map<String, Integer> counts = countByType(claims);
    IO.println("Counts: " + counts);
    IO.println("Most frequent: " + mostFrequent(counts));
}

int premiumFor(Map<String, Integer> tariffs, String code) {
    return tariffs.getOrDefault(code, 0);
}

Map<String, Integer> countByType(List<String> claimTypes) {
    Map<String, Integer> counts = new HashMap<>();
    for (String type : claimTypes) {
        counts.put(type, counts.getOrDefault(type, 0) + 1);
    }
    return counts;
}

String mostFrequent(Map<String, Integer> counts) {
    String best = "";
    int bestCount = 0;
    for (Map.Entry<String, Integer> entry : counts.entrySet()) {
        if (entry.getValue() > bestCount) {
            best = entry.getKey();
            bestCount = entry.getValue();
        }
    }
    return best;
}
