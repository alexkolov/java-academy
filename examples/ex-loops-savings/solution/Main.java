void main() {
    IO.println("1000 EUR at 5 % to reach 1500 EUR: " + yearsUntil(1000, 5, 1500) + " years");
}

int yearsUntil(double balance, double ratePercent, double target) {
    if (balance >= target) {
        return 0;
    }
    if (ratePercent <= 0) {
        return -1;
    }
    int years = 0;
    while (balance < target) {
        balance = balance + balance * ratePercent / 100;
        years++;
    }
    return years;
}
