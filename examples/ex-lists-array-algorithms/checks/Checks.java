import java.util.Arrays;

final class Checks {
    static void define(CheckKit t) {
        t.check("index-of", () -> {
            String[] policies = {"POL-3007", "POL-1001", "POL-2042"};
            t.expectEquals(1, t.call("indexOf", policies, "POL-1001"), "indexOf(policies, \"POL-1001\")");
            t.expectEquals(0, t.call("indexOf", policies, "POL-3007"), "indexOf(policies, \"POL-3007\")");
            t.expectEquals(-1, t.call("indexOf", policies, "POL-9999"), "indexOf(policies, \"POL-9999\") – not found");
            // A string built at runtime is a different object – only equals finds it.
            String built = new StringBuilder("POL-").append(2042).toString();
            t.expectEquals(2, t.call("indexOf", policies, built), "indexOf with a number built at runtime (use equals, not ==)");
        });
        t.check("count-above", () -> {
            int[] amounts = {250, 1200, 80, 4300, 640};
            t.expectEquals(3, t.call("countAbove", amounts, 500), "countAbove({250, 1200, 80, 4300, 640}, 500)");
            t.expectEquals(1, t.call("countAbove", amounts, 1200), "countAbove(…, 1200) – 1200 itself is not above 1200");
            t.expectEquals(0, t.call("countAbove", new int[0], 0), "countAbove({}, 0)");
        });
        t.check("reversed", () -> {
            int[] values = {1, 2, 3, 4};
            t.expectEquals(new int[] {4, 3, 2, 1}, t.call("reversed", (Object) values), "reversed({1, 2, 3, 4})");
            t.expectEquals(new int[] {1, 2, 3, 4}, values, "The original array after reversed(…) – create a new array instead of changing it");
            t.expectEquals(new int[] {7, 5, 9}, t.call("reversed", (Object) new int[] {9, 5, 7}), "reversed({9, 5, 7})");
        });
        t.check("sorted-text", () -> {
            int[] amounts = {250, 1200, 80};
            t.expectEquals("[80, 250, 1200]", t.call("sortedText", (Object) amounts), "sortedText({250, 1200, 80})");
            t.expectEquals("[250, 1200, 80]", Arrays.toString(amounts), "The original array after sortedText(…) – sort a clone()");
        });
    }
}
