import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A tiny version of what Spring Data JPA does with repository method names:
 * findByLastNameAndCity  ->  SELECT c FROM Customer c WHERE c.lastName = ?1 AND c.city = ?2
 */
final class QueryDerivation {
    private static final String PREFIX = "findBy";
    private static final Pattern CONNECTOR = Pattern.compile("(And|Or)(?=[A-Z])");

    private QueryDerivation() {}

    static String toJpql(String entity, String methodName) {
        if (!methodName.startsWith(PREFIX) || methodName.length() == PREFIX.length()) {
            throw new IllegalArgumentException("Expected findBy<Property>…, got " + methodName);
        }
        String criteria = methodName.substring(PREFIX.length());
        String alias = entity.substring(0, 1).toLowerCase();

        StringBuilder where = new StringBuilder();
        Matcher connector = CONNECTOR.matcher(criteria);
        int start = 0;
        int parameter = 1;
        while (connector.find()) {
            where.append(condition(alias, criteria.substring(start, connector.start()), parameter++))
                    .append(' ').append(connector.group(1).toUpperCase()).append(' ');
            start = connector.end();
        }
        where.append(condition(alias, criteria.substring(start), parameter));

        return "SELECT " + alias + " FROM " + entity + " " + alias + " WHERE " + where;
    }

    private static String condition(String alias, String property, int parameter) {
        String field = Character.toLowerCase(property.charAt(0)) + property.substring(1);
        return alias + "." + field + " = ?" + parameter;
    }
}
