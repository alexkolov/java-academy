void main() {
    IO.println(statusText("NEW"));
    IO.println(statusText("CHK"));
    IO.println("Fee for a water claim of 12000 EUR: " + handlingFee("WATER", 12000));
}

// TODO: use a switch expression (arrow form) to turn a status code into a text:
//   "NEW"          -> "Received"
//   "CHK" or "REV" -> "In review"
//   "APP"          -> "Approved"
//   "REJ"          -> "Rejected"
//   anything else  -> "Unknown status"
String statusText(String code) {
    return "";
}

// TODO: use a switch expression to compute the handling fee in EUR:
//   "GLASS"           -> 0
//   "THEFT"           -> 80
//   "WATER" or "FIRE" -> 250 if amount is above 10000, otherwise 100 (use a block with yield)
//   anything else     -> 50
int handlingFee(String type, int amount) {
    return -1;
}
