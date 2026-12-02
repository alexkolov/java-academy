void main() {
    IO.println(statusText("NEW"));
    IO.println(statusText("CHK"));
    IO.println("Fee for a water claim of 12000 EUR: " + handlingFee("WATER", 12000));
}

String statusText(String code) {
    return switch (code) {
        case "NEW" -> "Received";
        case "CHK", "REV" -> "In review";
        case "APP" -> "Approved";
        case "REJ" -> "Rejected";
        default -> "Unknown status";
    };
}

int handlingFee(String type, int amount) {
    return switch (type) {
        case "GLASS" -> 0;
        case "THEFT" -> 80;
        case "WATER", "FIRE" -> {
            if (amount > 10000) {
                yield 250;
            }
            yield 100;
        }
        default -> 50;
    };
}
