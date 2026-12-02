void main() {
    IO.println("Age 22, no claims: " + surchargePercent(22, false) + " %");
    IO.println("Age 40, claim:     " + surchargePercent(40, true) + " %");
    IO.println("Age 70, no claims: " + surchargePercent(70, false) + " %");
    IO.println("Customer type: " + customerType(40));
}

int surchargePercent(int age, boolean claimLastYear) {
    int percent;
    if (age < 25) {
        percent = 20;
    } else if (age < 65) {
        percent = 0;
    } else {
        percent = 10;
    }
    if (claimLastYear) {
        percent += 15;
    }
    return percent;
}

String customerType(int age) {
    return age < 25 ? "young driver" : "standard";
}
