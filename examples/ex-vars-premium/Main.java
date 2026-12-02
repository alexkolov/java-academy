void main() {
    IO.println("Yearly premium for 45 per month: " + yearlyPremium(45));
    IO.println("30 months = " + fullYears(30) + " years and " + remainingMonths(30) + " months");
    IO.println("Insurance tax on 10000 cents: " + insuranceTaxCents(10000));
    IO.println("Average of 3 and 4: " + average(3, 4));
}

// TODO: return the premium for a whole year (12 months)
int yearlyPremium(int monthly) {
    return 0;
}

// TODO: how many full years are in the given number of months?
int fullYears(int months) {
    return 0;
}

// TODO: how many months are left over after the full years?
int remainingMonths(int months) {
    return 0;
}

// TODO: the insurance tax is 19 % of the net premium (in cents).
// Multiply first, then divide by 100 – the result is cut off to whole cents.
int insuranceTaxCents(int netCents) {
    return 0;
}

// TODO: the average of a and b – average(3, 4) must be 3.5, not 3.0
double average(int a, int b) {
    return (a + b) / 2;
}
