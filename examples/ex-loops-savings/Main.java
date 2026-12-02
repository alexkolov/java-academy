void main() {
    IO.println("1000 EUR at 5 % to reach 1500 EUR: " + yearsUntil(1000, 5, 1500) + " years");
}

// How many full years does it take until the balance reaches (>=) the target?
// Each year the bank adds ratePercent % interest to the balance.
// TODO: if the balance already reaches the target, return 0
// TODO: if ratePercent is 0 or less, the target can never be reached – return -1 (no endless loop!)
// TODO: otherwise use a while loop that adds the interest and counts the years
int yearsUntil(double balance, double ratePercent, double target) {
    int years = 0;
    return years;
}
