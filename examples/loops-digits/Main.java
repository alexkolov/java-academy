void main() {
    int number = 40721;

    int digitSum = 0;
    int digits = 0;
    int reversed = 0;
    int rest = number;
    while (rest > 0) {
        int digit = rest % 10;        // last digit
        digitSum += digit;
        digits++;
        reversed = reversed * 10 + digit;
        rest = rest / 10;             // drop the last digit
    }

    IO.println("Number:    " + number);
    IO.println("Digits:    " + digits);
    IO.println("Digit sum: " + digitSum);
    IO.println("Reversed:  " + reversed);
}
