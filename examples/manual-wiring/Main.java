// Without a framework, your code creates and connects every object itself ("wiring").

class PremiumCalculator {
    int yearlyPremium(int age, int insuredSum) {
        int base = insuredSum / 500;             // 0.2 % of the insured sum
        return age < 25 ? base * 3 / 2 : base;   // young drivers pay 50 % more
    }
}

class PolicyRepository {
    private final List<String> policies = new ArrayList<>();

    void save(String policy) {
        policies.add(policy);
        IO.println("  saved:  " + policy);
    }
}

class AuditLog {
    void record(String event) {
        IO.println("  audit:  " + event);
    }
}

class PolicyService {
    private final PremiumCalculator calculator;
    private final PolicyRepository repository;
    private final AuditLog audit;

    // The service gets everything it needs from outside – it doesn't call "new" itself.
    PolicyService(PremiumCalculator calculator, PolicyRepository repository, AuditLog audit) {
        this.calculator = calculator;
        this.repository = repository;
        this.audit = audit;
    }

    void createPolicy(String customer, int age, int insuredSum) {
        int premium = calculator.yearlyPremium(age, insuredSum);
        repository.save(customer + ", premium " + premium + " EUR/year");
        audit.record("policy created for " + customer);
    }
}

void main() {
    // The wiring: who needs whom, in which order? With 4 classes that's easy.
    // A real insurance backend has hundreds – plus a database, HTTP, security, transactions …
    var calculator = new PremiumCalculator();
    var repository = new PolicyRepository();
    var audit = new AuditLog();
    var service = new PolicyService(calculator, repository, audit);

    service.createPolicy("Ada", 22, 20_000);
    service.createPolicy("Linus", 41, 35_000);
}
