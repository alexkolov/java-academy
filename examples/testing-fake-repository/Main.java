// Production code: a service that depends on an interface, not on a database.
record Policy(String number, String status) {}

interface PolicyRepository {
    Optional<Policy> findByNumber(String number);

    void save(Policy policy);
}

class CancellationService {
    private final PolicyRepository policies;

    CancellationService(PolicyRepository policies) {      // constructor injection
        this.policies = policies;
    }

    Policy cancel(String number) {
        Policy policy = policies.findByNumber(number)
                .orElseThrow(() -> new IllegalArgumentException("Unknown policy " + number));
        if (policy.status().equals("CANCELLED")) {
            throw new IllegalStateException("Policy " + number + " is already cancelled");
        }
        Policy cancelled = new Policy(number, "CANCELLED");
        policies.save(cancelled);
        return cancelled;
    }
}

// Test code: a hand-written fake that keeps policies in a map and remembers what was saved.
class FakePolicyRepository implements PolicyRepository {
    final Map<String, Policy> data = new HashMap<>();
    final List<Policy> saved = new ArrayList<>();

    public Optional<Policy> findByNumber(String number) {
        return Optional.ofNullable(data.get(number));
    }

    public void save(Policy policy) {
        data.put(policy.number(), policy);
        saved.add(policy);
    }
}

void main() {
    // Arrange: no database, no Spring – just objects.
    var repository = new FakePolicyRepository();
    repository.data.put("KFZ-1", new Policy("KFZ-1", "ACTIVE"));
    var service = new CancellationService(repository);

    // Act
    Policy result = service.cancel("KFZ-1");

    // Assert: on the return value and on the interaction with the dependency.
    IO.println("status:  " + result.status());
    IO.println("saved:   " + repository.saved);

    // Error cases are just as important – and easy to set up with a fake.
    for (String number : List.of("KFZ-1", "KFZ-404")) {
        try {
            service.cancel(number);
        } catch (RuntimeException e) {
            IO.println("refused: " + e.getMessage());
        }
    }
    IO.println("saves:   " + repository.saved.size() + " (nothing saved for refused cancellations)");
}
