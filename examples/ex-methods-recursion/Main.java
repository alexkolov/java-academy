void main() {
    IO.println("5! = " + factorial(5));
    IO.println("Digit sum of 2024: " + digitSum(2024));
    IO.println("2^10 = " + power(2, 10));
}

// TODO: n! = n * (n - 1) * … * 1, and 0! = 1! = 1.
//       Base case: n <= 1 returns 1. Recursive case: n * factorial(n - 1).
long factorial(int n) {
    return 0;
}

// TODO: the sum of all digits, e.g. digitSum(2024) = 2 + 0 + 2 + 4 = 8.
//       Hint: n % 10 is the last digit, n / 10 drops it. A single digit (n < 10) is its own sum.
int digitSum(int n) {
    return 0;
}

// TODO: base to the power of exponent, e.g. power(2, 3) = 2 * 2 * 2 = 8.
//       Base case: exponent 0 returns 1. Recursive case: base * power(base, exponent - 1).
long power(int base, int exponent) {
    return 0;
}
