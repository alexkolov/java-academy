---
title: Common Loop Algorithms
minutes: 9
summary: |-
  - **Sum and average:** accumulate in the loop, divide after it. Cast to `double` (`(double) sum / n`), or integer division cuts the decimals.
  - **Minimum and maximum:** start with `Integer.MAX_VALUE` / `Integer.MIN_VALUE` (or the first value) and replace it when a smaller/larger value comes along.
  - **Digits:** `n % 10` is the last digit, `n / 10` drops it. Loop `while (n > 0)` to visit every digit from the right.
  - **Check digits** like the Luhn check (credit cards, many IDs) are digit loops: double every second digit from the right, sum up, check `sum % 10 == 0`.
  - **FizzBuzz:** test the most specific condition first (`n % 3 == 0 && n % 5 == 0`), then the general ones.

  ```java
  while (n > 0) {
      sum += n % 10;   // last digit
      n /= 10;         // drop it
  }
  ```
quiz:
  - question: Why is `max` initialized with `Integer.MIN_VALUE` and not with `0`?
    options:
      - '`0` is not a valid `int`'
      - If all values were negative, `0` would wrongly stay the maximum
      - '`Integer.MIN_VALUE` is faster'
      - It makes no difference
    answer: 1
  - question: What are `n % 10` and `n / 10` for `n = 4072`?
    options: ['`2` and `407`', '`4` and `072`', '`407` and `2`', '`0` and `4072`']
    answer: 0
  - question: 'What does `IO.println(7 / 2);` print, given that `7` and `2` are `int` values?'
    options: ['`3.5`', '`3`', '`4`', '`3.0`']
    answer: 1
    explanation: Integer division drops the decimals. For the average, write `(double) sum / n` so that the division is done with `double`.
exercise:
  example: ex-loops-algorithms
  title: FizzBuzz, digit sum and the Luhn check
  task: |
    Complete the three methods in `Main.java`:

    1. `fizzBuzz(n)` returns `"FizzBuzz"` if `n` is divisible by 3 **and** by 5, `"Fizz"` if only by 3, `"Buzz"` if only by 5, otherwise the number as text (`"" + n`).
    2. `digitSum(n)` returns the sum of the digits of `n`, e.g. `digitSum(40721)` is `4 + 0 + 7 + 2 + 1 = 14`. Use a `while` loop with `% 10` and `/ 10`.
    3. `isValidLuhn(number)` implements the **Luhn check**:
       - walk through the digits from the **right**,
       - double every **second** digit (the 2nd, 4th, … from the right); if the result is above 9, subtract 9,
       - add all digits up – the number is valid if the total is divisible by 10.

       `79927398713` is valid, `79927398710` is not.

    The numbers are `long`, because a 16-digit card number doesn't fit into an `int`. `(int) (n % 10)` turns the last digit back into an `int`.
  checks:
    fizzbuzz: '`fizzBuzz` returns `Fizz`, `Buzz`, `FizzBuzz` or the number'
    digit-sum: '`digitSum` adds up all digits'
    luhn-valid: '`isValidLuhn` accepts valid numbers'
    luhn-invalid: '`isValidLuhn` rejects numbers with a wrong digit'
---

# Common Loop Algorithms

A handful of loop patterns come up again and again – in interviews, in coding tests on your first project, and in real code. Learn them once, and you'll recognize them everywhere.

## Sum and average

You saw the accumulator in the last lesson. The average is the sum divided by the count – with one trap: if both are `int`, Java does integer division and cuts off the decimals. `7 / 2` is `3`, not `3.5`. Cast one side to `double` first: `(double) sum / n`.

And think about the edge case: with `n = 0` there is no average. Check that before you divide.

## Minimum and maximum

To find the smallest and largest value, keep the best candidate so far and replace it whenever a better one turns up:

::tryit{loops-min-max}

The start values matter. `Integer.MAX_VALUE` (2147483647) is larger than any real input, so the first value always replaces it as `min`. Starting `max` with `0` would look fine – until all values are negative, like account balances in overdraft. Then `0` would stay the maximum, although no account has it. Another safe option is to start with the first value you read.

Change the input in the example: try other amounts, or a single claim.

## Working with digits

Numbers often carry structure in their digits: account numbers, policy numbers, check digits. Two operators take a number apart:

- `n % 10` – the remainder of dividing by 10 – is the **last digit**: `4072 % 10` is `2`.
- `n / 10` – integer division – **drops** the last digit: `4072 / 10` is `407`.

Repeat both until nothing is left, and you visit every digit from right to left:

::tryit{loops-digits}

The reversed number shows a useful trick: `reversed * 10 + digit` shifts the existing digits one place to the left and appends the new one.

## Check digits

Banks and card networks don't trust that a number was typed correctly. They add a **check digit** – a digit calculated from the others – so that a typo is caught right at the input, before any money moves.

The **Luhn algorithm** protects credit card numbers and many other IDs. It is a digit loop:

1. Walk through the digits from the right.
2. Double every second digit (the 2nd, 4th, … from the right). If the result is above 9, subtract 9 (so 7 → 14 → 5).
3. Add everything up. The number is valid if the sum is divisible by 10.

For `18`: the 8 stays, the 1 is doubled to 2, the sum is 10 – valid. For `81`: 1 + 16 − 9 = 8 – invalid. Luhn catches every single wrong digit and most swapped neighbours. The German IBAN uses a different, stronger check (modulo 97) – but the idea is the same.

## FizzBuzz

A classic interview task: print the numbers from 1 to 100, but "Fizz" for multiples of 3, "Buzz" for multiples of 5 and "FizzBuzz" for multiples of both.

```java
for (int i = 1; i <= 15; i++) {
    if (i % 3 == 0 && i % 5 == 0) {
        IO.println("FizzBuzz");
    } else if (i % 3 == 0) {
        IO.println("Fizz");
    } else if (i % 5 == 0) {
        IO.println("Buzz");
    } else {
        IO.println(i);
    }
}
```

It tests exactly what you learned in the last two chapters: loops, `%`, and the order of `else if` conditions. Put the "both" case first – otherwise 15 would match `i % 3 == 0` and print just "Fizz". The same rule applies to business rules: the most specific case goes first.
