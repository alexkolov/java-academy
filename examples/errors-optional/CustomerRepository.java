import java.util.Map;
import java.util.Optional;

// Like a Spring Data repository: findById returns an Optional instead of null.
public class CustomerRepository {
    private final Map<String, Customer> customers = Map.of(
            "K-1", new Customer("K-1", "Ada Lovelace", "ada@example.com"),
            "K-2", new Customer("K-2", "Alan Turing", null));

    Optional<Customer> findById(String id) {
        return Optional.ofNullable(customers.get(id));   // empty if the map has no entry
    }
}
