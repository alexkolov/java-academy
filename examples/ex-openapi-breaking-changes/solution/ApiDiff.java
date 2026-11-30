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
        for (var property : oldSchema.entrySet()) {
            String name = property.getKey();
            String newType = newSchema.get(name);
            if (newType == null) {
                problems.add("removed: " + name);
            } else if (!newType.equals(property.getValue())) {
                problems.add("type changed: " + name + " (" + property.getValue() + " -> " + newType + ")");
            }
        }
        problems.sort(null);
        return problems;
    }
}
