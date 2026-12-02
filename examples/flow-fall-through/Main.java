void main() {
    String status = "NEW";
    String text = "";

    // Old-style switch with colons: without break, execution FALLS THROUGH into the next case.
    switch (status) {
        case "NEW":
            text = "Claim received";
            // break is missing here!
        case "PAID":
            text = "Claim paid";
            break;
        default:
            text = "Unknown";
    }
    IO.println(text);   // prints "Claim paid" for a NEW claim – a real bug
}
