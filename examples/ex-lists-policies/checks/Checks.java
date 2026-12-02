import java.util.ArrayList;
import java.util.List;

final class Checks {
    static void define(CheckKit t) {
        t.check("valid", () -> {
            List<String> numbers = List.of("POL-1001", "TMP-17", "POL-1002", "pol-3", "POL-1001");
            t.expectEquals(List.of("POL-1001", "POL-1002", "POL-1001"), t.call("validPolicies", numbers),
                "validPolicies([POL-1001, TMP-17, POL-1002, pol-3, POL-1001])");
            t.expectEquals(List.of(), t.call("validPolicies", List.of("TMP-1")), "validPolicies([TMP-1])");
        });
        t.check("unique", () -> {
            t.expectEquals(List.of("POL-1001", "TMP-17", "POL-1002"),
                t.call("withoutDuplicates", List.of("POL-1001", "TMP-17", "POL-1001", "POL-1002", "TMP-17")),
                "withoutDuplicates([POL-1001, TMP-17, POL-1001, POL-1002, TMP-17])");
            t.expectEquals(List.of(), t.call("withoutDuplicates", List.of()), "withoutDuplicates([])");
        });
        t.check("sum", () -> {
            t.expectEquals(5830, t.call("sum", List.of(250, 1200, 80, 4300)), "sum([250, 1200, 80, 4300])");
            t.expectEquals(0, t.call("sum", List.of()), "sum([])");
        });
        t.check("large", () -> {
            List<Integer> amounts = new ArrayList<>(List.of(250, 1200, 80, 4300, 1000));
            t.expectEquals(List.of(1200, 4300, 1000), t.call("largeClaims", amounts, 1000),
                "largeClaims([250, 1200, 80, 4300, 1000], 1000) – 1000 itself counts");
            t.expectEquals(List.of(250, 1200, 80, 4300, 1000), amounts, "The input list after largeClaims(…) – don't change it, build a new list");
        });
    }
}
