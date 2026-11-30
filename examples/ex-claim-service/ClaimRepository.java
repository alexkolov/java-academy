import java.util.ArrayList;
import java.util.List;

/** Repository: stores claims and hands out ids (in a real app the database would do this). */
class ClaimRepository {
    private final List<Claim> claims = new ArrayList<>();

    String nextId() {
        return "CL-" + (claims.size() + 1);
    }

    Claim save(Claim claim) {
        claims.add(claim);
        return claim;
    }

    List<Claim> findAll() {
        return List.copyOf(claims);
    }
}
