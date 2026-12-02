import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;

final class Checks {
    static void define(CheckKit t) {
        t.check("valid-input", () -> {
            t.expectEquals(42, Main.readAge(inputs("42")), "readAge(...) with the input 42");
            t.expectEquals(18, Main.readAge(inputs(" 18 ")), "readAge(...) with the input \" 18 \"");
        });
        t.check("not-a-number", () -> {
            int[] age = new int[1];
            String output = t.captureOutput("", () -> age[0] = Main.readAge(inputs("abc", "4 2", "35")));
            t.expectEquals(35, age[0], "readAge(...) with the inputs abc, 4 2, 35");
            t.expectContains(output, "Please enter a whole number.", "Output for the input abc");
        });
        t.check("range", () -> {
            int[] age = new int[1];
            String output = t.captureOutput("", () -> age[0] = Main.readAge(inputs("17", "121", "120")));
            t.expectEquals(120, age[0], "readAge(...) with the inputs 17, 121, 120 – 18 and 120 are allowed");
            t.expectContains(output, "The age must be between 18 and 120.", "Output for the input 17");
        });
    }

    /** Simulated user input: returns the given lines one by one, then null (no more input). */
    private static Supplier<String> inputs(String... lines) {
        Iterator<String> it = List.of(lines).iterator();
        return () -> it.hasNext() ? it.next() : null;
    }
}
