void main() {
    IO.println("Yearly premium for 45 per month: " + yearlyPremium(45));
    IO.println("30 months = " + fullYears(30) + " years and " + remainingMonths(30) + " months");
    IO.println("Insurance tax on 10000 cents: " + insuranceTaxCents(10000));
    IO.println("Average of 3 and 4: " + average(3, 4));
}

int yearlyPremium(int monthly) {
    return monthly * 12;
}

int fullYears(int months) {
    return months / 12;
}

int remainingMonths(int months) {
    return months % 12;
}

int insuranceTaxCents(int netCents) {
    return netCents * 19 / 100;
}

double average(int a, int b) {
    return (a + b) / 2.0;
}
