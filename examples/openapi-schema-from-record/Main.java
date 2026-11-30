import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Code-first documentation in a nutshell: read the components of a record at runtime and
 * describe them as an OpenAPI schema. springdoc-openapi does the same – with far more detail.
 */
public class Main {
    enum PolicyStatus { ACTIVE, CANCELLED }

    record PolicyResponse(String number, PolicyStatus status, BigDecimal yearlyPremium,
                          LocalDate startDate, List<String> coverages, boolean paperless) {}

    public static void main(String[] args) {
        printSchema(PolicyResponse.class);
    }

    static void printSchema(Class<? extends Record> type) {
        System.out.println("components:");
        System.out.println("  schemas:");
        System.out.println("    " + type.getSimpleName() + ":");
        System.out.println("      type: object");
        System.out.println("      properties:");
        for (RecordComponent component : type.getRecordComponents()) {
            System.out.println("        " + component.getName() + ":");
            for (String line : describe(component.getType())) {
                System.out.println("          " + line);
            }
        }
    }

    /** Maps a Java type to OpenAPI type keywords (simplified). */
    static List<String> describe(Class<?> javaType) {
        if (javaType == String.class) return List.of("type: string");
        if (javaType == boolean.class || javaType == Boolean.class) return List.of("type: boolean");
        if (javaType == int.class || javaType == Integer.class) return List.of("type: integer", "format: int32");
        if (javaType == long.class || javaType == Long.class) return List.of("type: integer", "format: int64");
        if (javaType == BigDecimal.class) return List.of("type: number");
        if (javaType == LocalDate.class) return List.of("type: string", "format: date");
        if (List.class.isAssignableFrom(javaType)) return List.of("type: array", "items: {}   # element type is erased – real tools read the generic signature");
        if (javaType.isEnum()) {
            var names = java.util.Arrays.stream(javaType.getEnumConstants()).map(Object::toString).toList();
            return List.of("type: string", "enum: " + names);
        }
        return List.of("$ref: '#/components/schemas/" + javaType.getSimpleName() + "'");
    }
}
