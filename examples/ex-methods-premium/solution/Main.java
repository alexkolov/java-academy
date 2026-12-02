void main() {
    IO.println("Monthly: " + monthlyPremium(1200.0));
    IO.println("Interest: " + yearlyInterest(1000.0, 2.0));
    IO.println("Total at 22: " + totalPremium(800, 22));
}

double monthlyPremium(double yearlyPremium) {
    return yearlyPremium / 12;
}

double yearlyInterest(double balance, double ratePercent) {
    return balance * ratePercent / 100;
}

int youngDriverSurcharge(int age) {
    if (age < 25) {
        return 300;
    }
    return 0;
}

int totalPremium(int basePremium, int age) {
    return basePremium + youngDriverSurcharge(age);
}
