void main() {
    IO.println("Monthly: " + monthlyPremium(1200.0));
    IO.println("Interest: " + yearlyInterest(1000.0, 2.0));
    IO.println("Total at 22: " + totalPremium(800, 22));
}

// TODO: return the yearly premium divided into 12 monthly payments
double monthlyPremium(double yearlyPremium) {
    return 0;
}

// TODO: return the interest for one year: balance * ratePercent / 100
double yearlyInterest(double balance, double ratePercent) {
    return 0;
}

// TODO: drivers under 25 pay a surcharge of 300, everyone else 0
int youngDriverSurcharge(int age) {
    return 0;
}

// TODO: return the total yearly premium: basePremium plus the surcharge for this age.
//       Reuse youngDriverSurcharge – don't repeat the rule here.
int totalPremium(int basePremium, int age) {
    return basePremium;
}
