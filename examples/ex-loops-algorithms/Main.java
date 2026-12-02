void main() {
    for (int i = 1; i <= 15; i++) {
        IO.println(fizzBuzz(i));
    }
    IO.println("Digit sum of 40721: " + digitSum(40721));
    IO.println("79927398713 valid: " + isValidLuhn(79927398713L));
}

// TODO: return "FizzBuzz" if n is divisible by 3 and by 5, "Fizz" if only by 3, "Buzz" if only by 5,
//       otherwise the number as text (e.g. "7")
String fizzBuzz(int n) {
    return "";
}

// TODO: add up the digits of n with a while loop (% 10 gives the last digit, / 10 drops it)
int digitSum(long n) {
    return 0;
}

// The Luhn check (used for credit card numbers and many IDs):
// - go through the digits from the RIGHT
// - double every second digit (the 2nd, 4th, ... from the right); if the result is above 9, subtract 9
// - add everything up; the number is valid if the total is divisible by 10
// TODO: implement it with a while loop and a counter that tells you which digit to double
boolean isValidLuhn(long number) {
    return false;
}
