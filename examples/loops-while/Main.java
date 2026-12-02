void main() {
    // How many years until a debt of 10000 EUR is paid off with 3000 EUR per year?
    int debt = 10000;
    int years = 0;

    while (debt > 0) {          // checked BEFORE every round
        debt = debt - 3000;
        years++;
        IO.println("After year " + years + ": " + debt + " EUR left");
    }
    IO.println("Paid off after " + years + " years.");
}
