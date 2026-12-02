// A tiny simulation of Spring Boot auto-configuration – no Spring involved.
// Boot decides at startup which beans to create, based on conditions such as
// "is this class on the classpath?" (@ConditionalOnClass) and
// "has the developer already defined such a bean?" (@ConditionalOnMissingBean).

interface PolicyStore {
    String describe();
}

record PostgresPolicyStore() implements PolicyStore {
    public String describe() { return "PostgreSQL connection pool"; }
}

record InMemoryPolicyStore() implements PolicyStore {
    public String describe() { return "embedded in-memory store (fallback)"; }
}

record CustomPolicyStore(String name) implements PolicyStore {
    public String describe() { return "your own bean: " + name; }
}

// Try changing this to true: you define the bean yourself, and Boot backs off.
final boolean userDefinesStore = false;

// The "application context": bean type → bean
final Map<Class<?>, Object> context = new LinkedHashMap<>();

// @ConditionalOnClass: is the library on the classpath?
boolean onClass(String className) {
    try {
        Class.forName(className);
        return true;
    } catch (ClassNotFoundException e) {
        return false;
    }
}

// @ConditionalOnMissingBean: has nobody registered a bean of this type yet?
boolean onMissingBean(Class<?> type) {
    return !context.containsKey(type);
}

void report(String autoConfig, boolean matched, String reason) {
    IO.println((matched ? "  MATCH     " : "  NO MATCH  ") + autoConfig + " – " + reason);
}

void main() {
    // 1. Component scan: your own beans are registered first.
    if (userDefinesStore) {
        context.put(PolicyStore.class, new CustomPolicyStore("MainframePolicyStore"));
    }

    // 2. Auto-configuration runs afterwards and checks its conditions.
    IO.println("Conditions evaluation report:");

    boolean driverPresent = onClass("org.postgresql.Driver");
    boolean postgresMatches = driverPresent && onMissingBean(PolicyStore.class);
    report("PostgresAutoConfiguration", postgresMatches,
            !driverPresent ? "class org.postgresql.Driver not found"
                    : !postgresMatches ? "a PolicyStore bean already exists" : "driver found, no PolicyStore bean yet");
    if (postgresMatches) {
        context.put(PolicyStore.class, new PostgresPolicyStore());
    }

    boolean fallbackMatches = onMissingBean(PolicyStore.class);
    report("InMemoryStoreAutoConfiguration", fallbackMatches,
            fallbackMatches ? "no PolicyStore bean yet" : "a PolicyStore bean already exists");
    if (fallbackMatches) {
        context.put(PolicyStore.class, new InMemoryPolicyStore());
    }

    // 3. The application uses whatever bean ended up in the context.
    var store = (PolicyStore) context.get(PolicyStore.class);
    IO.println();
    IO.println("PolicyStore in use: " + store.describe());
}
