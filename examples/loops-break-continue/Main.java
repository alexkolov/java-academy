void main() {
    // continue: skip some rounds, keep going
    int rate = 250;      // monthly loan repayment in EUR
    int paid = 0;
    for (int month = 1; month <= 12; month++) {
        if (month == 7 || month == 8) {
            IO.println("Month " + month + ": payment holiday");
            continue;            // skip the rest of this round, go on with the next month
        }
        paid += rate;
    }
    IO.println("Paid this year: " + paid + " EUR");

    // break: stop as soon as the answer is known
    double balance = 1000.0;
    int year = 0;
    while (true) {
        year++;
        balance = balance * 1.05;
        if (balance >= 1500) {
            break;               // leave the loop immediately
        }
    }
    IO.println("1500 EUR reached in year " + year);
}
