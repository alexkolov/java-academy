final class Checks {
    static void define(CheckKit t) {
        t.check("fizzbuzz", () -> {
            t.expectEquals("1", t.call("fizzBuzz", 1), "fizzBuzz(1)");
            t.expectEquals("Fizz", t.call("fizzBuzz", 9), "fizzBuzz(9)");
            t.expectEquals("Buzz", t.call("fizzBuzz", 10), "fizzBuzz(10)");
            t.expectEquals("FizzBuzz", t.call("fizzBuzz", 30), "fizzBuzz(30) – check 'divisible by 3 and by 5' first");
            t.expectEquals("7", t.call("fizzBuzz", 7), "fizzBuzz(7)");
        });
        t.check("digit-sum", () -> {
            t.expectEquals(14, t.call("digitSum", 40721L), "digitSum(40721)");
            t.expectEquals(9, t.call("digitSum", 9L), "digitSum(9)");
            t.expectEquals(1, t.call("digitSum", 1000000L), "digitSum(1000000) – zeros add nothing");
        });
        t.check("luhn-valid", () -> {
            t.expect((Boolean) t.call("isValidLuhn", 79927398713L), "isValidLuhn(79927398713) should be true.");
            t.expect((Boolean) t.call("isValidLuhn", 4539148803436467L), "isValidLuhn(4539148803436467) should be true – it is a valid test card number.");
            t.expect((Boolean) t.call("isValidLuhn", 18L), "isValidLuhn(18) should be true: 8 + 1 * 2 = 10.");
        });
        t.check("luhn-invalid", () -> {
            t.expect(!(Boolean) t.call("isValidLuhn", 79927398710L), "isValidLuhn(79927398710) should be false – the last digit is wrong.");
            t.expect(!(Boolean) t.call("isValidLuhn", 4539148803436468L), "isValidLuhn(4539148803436468) should be false.");
            t.expect(!(Boolean) t.call("isValidLuhn", 81L), "isValidLuhn(81) should be false – double the 2nd digit from the RIGHT, not from the left.");
        });
    }
}
