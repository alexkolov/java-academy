import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * What a Spring @RestController for /policies does – without Spring.
 * Each method stands for one endpoint and returns the HTTP response.
 */
class PolicyController {
    private final Map<String, Policy> policies = new LinkedHashMap<>();
    private int nextNumber = 1;

    /** GET /policies/{number} */
    Response get(String number) {
        Policy policy = policies.get(number);
        return policy == null ? new Response(404, null, null) : new Response(200, policy, null);
    }

    /** POST /policies */
    Response create(PolicyRequest request) {
        if (request.holder() == null || request.holder().isBlank()) {
            return new Response(400, "holder must not be blank", null);
        }
        if (request.yearlyPremium() == null || request.yearlyPremium().compareTo(BigDecimal.ZERO) <= 0) {
            return new Response(400, "yearlyPremium must be greater than 0", null);
        }
        String number = "P-" + nextNumber++;
        Policy policy = new Policy(number, request.holder(), request.yearlyPremium());
        policies.put(number, policy);
        return new Response(201, policy, "/policies/" + number);
    }

    /** DELETE /policies/{number} */
    Response delete(String number) {
        return policies.remove(number) != null ? new Response(204, null, null) : new Response(404, null, null);
    }
}
