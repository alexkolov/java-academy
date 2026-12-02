void main() {
    int monthly = 47;

    IO.println("Yearly:   " + monthly * 12);   // 564
    IO.println("7 / 2   = " + 7 / 2);          // 3  – integer division cuts off
    IO.println("7 % 2   = " + 7 % 2);          // 1  – the remainder
    IO.println("7.0 / 2 = " + 7.0 / 2);        // 3.5 – one double makes it a double

    // Precedence: * and / before + and -
    IO.println("2 + 3 * 4   = " + (2 + 3 * 4));    // 14
    IO.println("(2 + 3) * 4 = " + ((2 + 3) * 4));  // 20

    // 100 months = how many years and months?
    int months = 100;
    IO.println(months + " months = " + months / 12 + " years and " + months % 12 + " months");

    // Compound assignment and increment
    int balance = 1000;
    balance += 250;    // balance = balance + 250
    balance -= 100;    // balance = balance - 100
    balance *= 2;      // balance = balance * 2
    IO.println("Balance: " + balance);   // 2300

    int claims = 0;
    claims++;          // claims = claims + 1
    claims++;
    claims--;
    IO.println("Claims: " + claims);     // 1
}
