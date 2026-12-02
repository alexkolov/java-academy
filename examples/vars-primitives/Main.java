void main() {
    // A variable has a type, a name and a value.
    int age = 34;                      // whole number
    long accountNumber = 1234567890123L; // big whole number – note the L
    double interestRate = 3.5;         // number with a decimal point
    boolean isCustomer = true;         // true or false
    char riskClass = 'B';              // one character, single quotes

    IO.println("Age: " + age);
    IO.println("Account number: " + accountNumber);
    IO.println("Interest rate: " + interestRate + " %");
    IO.println("Customer? " + isCustomer);
    IO.println("Risk class: " + riskClass);

    // Assign a new value – the type stays the same.
    age = 35;
    IO.println("Next year: " + age);

    // Try it: change age to "thirty-five" and press Run.
}
