void main() {
    IO.println(premium(500, 22));   // expected 550.0
}

// 10 % surcharge for drivers under 25 – but the result is wrong. Find out why with the debugger.
double premium(double base, int age) {
    double surcharge = age < 25 ? 10 / 100 : 0;
    return base * (1 + surcharge);
}
