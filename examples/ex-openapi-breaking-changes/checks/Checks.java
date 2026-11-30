import java.util.List;
import java.util.Map;

final class Checks {
    private static final Map<String, String> V1 = Map.of(
            "number", "string", "status", "string", "yearlyPremium", "number", "startDate", "string");

    static void define(CheckKit t) {
        t.check("removed", () -> {
            var newSchema = Map.of("number", "string", "status", "string", "yearlyPremium", "number");
            t.expectEquals(List.of("removed: startDate"), ApiDiff.breakingChanges(V1, newSchema),
                    "breakingChanges when startDate was removed");
        });
        t.check("type-changed", () -> {
            var newSchema = Map.of("number", "string", "status", "integer", "yearlyPremium", "number", "startDate", "string");
            t.expectEquals(List.of("type changed: status (string -> integer)"), ApiDiff.breakingChanges(V1, newSchema),
                    "breakingChanges when status changed from string to integer");
        });
        t.check("added-ok", () -> {
            var newSchema = Map.of("number", "string", "status", "string", "yearlyPremium", "number",
                    "startDate", "string", "currency", "string");
            t.expectEquals(List.of(), ApiDiff.breakingChanges(V1, newSchema),
                    "breakingChanges when only the property currency was added");
        });
        t.check("sorted", () -> {
            var newSchema = Map.of("yearlyPremium", "string", "currency", "string");
            t.expectEquals(
                    List.of("removed: number", "removed: startDate", "removed: status", "type changed: yearlyPremium (number -> string)"),
                    ApiDiff.breakingChanges(V1, newSchema),
                    "breakingChanges with several changes (sorted alphabetically)");
        });
    }
}
