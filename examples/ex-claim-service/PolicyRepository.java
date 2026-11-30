import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

/** Repository: in Spring an interface extending JpaRepository<Policy, String>. Here: fixed test data. */
class PolicyRepository {
    private final Map<String, Policy> policies = Map.of(
            "HR-1001", new Policy("HR-1001", true, LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)),
            "HR-1002", new Policy("HR-1002", false, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)));

    Optional<Policy> findById(String number) {
        return Optional.ofNullable(policies.get(number));
    }
}
