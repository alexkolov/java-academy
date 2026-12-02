void main() {
    IO.println("5! = " + factorial(5));
    IO.println("Digit sum of 2024: " + digitSum(2024));
    IO.println("2^10 = " + power(2, 10));
}

long factorial(int n) {
    if (n <= 1) {
        return 1;
    }
    return n * factorial(n - 1);
}

int digitSum(int n) {
    if (n < 10) {
        return n;
    }
    return n % 10 + digitSum(n / 10);
}

long power(int base, int exponent) {
    if (exponent == 0) {
        return 1;
    }
    return base * power(base, exponent - 1);
}
