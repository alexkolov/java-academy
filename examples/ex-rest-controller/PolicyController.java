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
        // TODO: 200 with the policy as body – or 404 (body null) if it doesn't exist
        return new Response(501, null, null);
    }

    /** POST /policies */
    Response create(PolicyRequest request) {
        // TODO 1: 400 (body: an error message) if the holder is null/blank
        //         or the premium is null or not greater than zero – store nothing then
        // TODO 2: otherwise create Policy "P-1", "P-2", … store it and return
        //         201 with the policy as body and the location "/policies/P-1"
        return new Response(501, null, null);
    }

    /** DELETE /policies/{number} */
    Response delete(String number) {
        // TODO: 204 (no body) if the policy existed and was removed, otherwise 404
        return new Response(501, null, null);
    }
}
