import java.util.Map;

public class Main {
    public static void main(String[] args) {
        // PolicyResponse in version 1.4 and in a proposed 1.5 of the API
        Map<String, String> v14 = Map.of(
                "number", "string",
                "status", "string",
                "yearlyPremium", "number",
                "startDate", "string");
        Map<String, String> v15 = Map.of(
                "number", "string",
                "status", "integer",              // changed!
                "yearlyPremium", "number",
                "currency", "string");            // added – fine; startDate removed!

        var problems = ApiDiff.breakingChanges(v14, v15);
        if (problems.isEmpty()) {
            System.out.println("No breaking changes – safe to release as a minor version.");
        } else {
            System.out.println("Breaking changes found:");
            problems.forEach(p -> System.out.println("  - " + p));
        }
    }
}
