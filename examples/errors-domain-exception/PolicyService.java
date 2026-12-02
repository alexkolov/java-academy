import java.util.Map;

public class PolicyService {
    private final Map<String, Long> premiums = Map.of("P-1001", 4250L, "P-1002", 2500L);

    long monthlyPremiumCents(String number) {
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException("Policy number is required");   // the caller made a mistake
        }
        Long premium = premiums.get(number);
        if (premium == null) {
            throw new PolicyNotFoundException(number);                          // a business problem
        }
        return premium;
    }
}
