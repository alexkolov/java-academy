import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Compares two versions of a response schema, like openapi-diff or oasdiff do in a CI pipeline.
 * A schema is given as a map: property name -> OpenAPI type, e.g. "yearlyPremium" -> "number".
 */
final class ApiDiff {
    private ApiDiff() {}

    static List<String> breakingChanges(Map<String, String> oldSchema, Map<String, String> newSchema) {
        List<String> problems = new ArrayList<>();
        // TODO 1: a property that exists in oldSchema but not in newSchema is breaking:
        //         add "removed: <name>"
        // TODO 2: a property whose type changed is breaking:
        //         add "type changed: <name> (<old type> -> <new type>)"
        // TODO 3: new properties are fine for a response – clients ignore unknown fields
        // TODO 4: return the messages sorted alphabetically, so the result is stable
        return problems;
    }
}
