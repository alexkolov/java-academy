void main() {
    for (int i = 1; i <= 15; i++) {
        IO.println(fizzBuzz(i));
    }
    IO.println("Digit sum of 40721: " + digitSum(40721));
    IO.println("79927398713 valid: " + isValidLuhn(79927398713L));
}

String fizzBuzz(int n) {
    if (n % 3 == 0 && n % 5 == 0) {
        return "FizzBuzz";
    } else if (n % 3 == 0) {
        return "Fizz";
    } else if (n % 5 == 0) {
        return "Buzz";
    }
    return "" + n;
}

int digitSum(long n) {
    int sum = 0;
    while (n > 0) {
        sum += (int) (n % 10);
        n = n / 10;
    }
    return sum;
}

boolean isValidLuhn(long number) {
    int sum = 0;
    int position = 1;                 // 1 = the rightmost digit
    while (number > 0) {
        int digit = (int) (number % 10);
        if (position % 2 == 0) {      // every second digit from the right
            digit = digit * 2;
            if (digit > 9) {
                digit = digit - 9;
            }
        }
        sum += digit;
        number = number / 10;
        position++;
    }
    return sum % 10 == 0;
}
