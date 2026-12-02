void main() {
    IO.println("Age 22, no claims: " + surchargePercent(22, false) + " %");
    IO.println("Age 40, claim:     " + surchargePercent(40, true) + " %");
    IO.println("Age 70, no claims: " + surchargePercent(70, false) + " %");
    IO.println("Customer type: " + customerType(40));
}

// Surcharge on the car insurance premium in percent.
// TODO: under 25 -> 20, 25 to 64 -> 0, 65 or older -> 10
// TODO: if there was a claim last year, add 15 on top
int surchargePercent(int age, boolean claimLastYear) {
    return 0;
}

// TODO: use the ternary operator: under 25 -> "young driver", otherwise "standard"
String customerType(int age) {
    return "";
}
