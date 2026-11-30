import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Simulates the N+1 select problem: loading N policies with a lazy "customer" relationship
 * runs 1 query for the policies plus 1 query per policy for its customer.
 */
public class Main {
    record Customer(long id, String name) {}

    record Policy(String number, long customerId) {}

    /** A fake database that counts the queries it receives. */
    static class Database {
        private final Map<Long, Customer> customers = Map.of(
                1L, new Customer(1, "Ada Lovelace"),
                2L, new Customer(2, "Linus Torvalds"),
                3L, new Customer(3, "Grace Hopper"));
        private final List<Policy> policies = List.of(
                new Policy("KFZ-1001", 1), new Policy("KFZ-1002", 2),
                new Policy("HR-2001", 3), new Policy("HR-2002", 1));
        int queries;

        List<Policy> selectPolicies() {
            log("SELECT * FROM policy");
            return policies;
        }

        Customer selectCustomer(long id) {
            log("SELECT * FROM customer WHERE id = " + id);
            return customers.get(id);
        }

        List<String> selectPoliciesJoinCustomers() {
            log("SELECT p.*, c.* FROM policy p JOIN customer c ON c.id = p.customer_id");
            List<String> rows = new ArrayList<>();
            for (Policy p : policies) {
                rows.add(p.number() + " -> " + customers.get(p.customerId()).name());
            }
            return rows;
        }

        private void log(String sql) {
            queries++;
            System.out.println("  SQL #" + queries + ": " + sql);
        }
    }

    public static void main(String[] args) {
        System.out.println("Lazy loading in a loop (N+1):");
        var db = new Database();
        for (Policy policy : db.selectPolicies()) {
            Customer customer = db.selectCustomer(policy.customerId());   // policy.getCustomer().getName()
            System.out.println("    " + policy.number() + " -> " + customer.name());
        }
        System.out.println("  => " + db.queries + " queries for 4 policies");

        System.out.println();
        System.out.println("Fetch join (JOIN FETCH / @EntityGraph):");
        var db2 = new Database();
        db2.selectPoliciesJoinCustomers().forEach(row -> System.out.println("    " + row));
        System.out.println("  => " + db2.queries + " query");
    }
}
