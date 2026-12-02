void main() {
    String status = "REVIEW";

    // Arrow form: no fall-through, several labels per case, the switch produces a value.
    String text = switch (status) {
        case "NEW" -> "Claim received";
        case "REVIEW", "WAITING" -> "Claim in progress";
        case "PAID" -> "Claim paid";
        case "REJECTED" -> "Claim rejected";
        default -> "Unknown status: " + status;
    };
    IO.println(text);

    // A block with yield when a case needs more than one expression.
    int day = 6;
    int processingDays = switch (day) {
        case 1, 2, 3, 4, 5 -> 2;
        case 6, 7 -> {
            IO.println("Weekend – processing starts on Monday.");
            yield 4;
        }
        default -> throw new IllegalArgumentException("No day " + day);
    };
    IO.println("Processing takes " + processingDays + " days.");
}
