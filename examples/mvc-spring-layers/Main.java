// The layers of a Spring Boot web application – simulated in plain Java.
// In Spring, the comments in [brackets] would be annotations, and Spring would wire the objects.

// ---- Domain: the business object (MVC model, part 1) ----
record Policy(String number, String customer, BigDecimal yearlyPremium, boolean active) {}

// ---- Repository: data access (MVC model, part 2)   [interface PolicyRepository extends JpaRepository<…>] ----
class PolicyRepository {
    private final Map<String, Policy> table = new LinkedHashMap<>();

    PolicyRepository() {
        save(new Policy("KFZ-1001", "Ada Lovelace", new BigDecimal("450.00"), true));
        save(new Policy("HR-2002", "Alan Turing", new BigDecimal("180.00"), false));
    }

    Optional<Policy> findById(String number) {
        return Optional.ofNullable(table.get(number));
    }

    List<Policy> findAll() {
        return List.copyOf(table.values());
    }

    void save(Policy policy) {
        table.put(policy.number(), policy);
    }
}

// ---- Service: business rules (MVC model, part 3)   [@Service] ----
class PolicyNotFoundException extends RuntimeException {
    PolicyNotFoundException(String number) {
        super("No policy with number " + number);
    }
}

class PolicyService {
    private final PolicyRepository repository;

    PolicyService(PolicyRepository repository) {      // constructor injection
        this.repository = repository;
    }

    Policy find(String number) {
        return repository.findById(number).orElseThrow(() -> new PolicyNotFoundException(number));
    }

    List<Policy> activePolicies() {
        return repository.findAll().stream().filter(Policy::active).toList();
    }
}

// ---- Controllers: HTTP <-> Java ----
// [@Controller] returns a view name and fills the model
class PolicyPageController {
    private final PolicyService service;

    PolicyPageController(PolicyService service) {
        this.service = service;
    }

    // [@GetMapping("/policies/{number}")]
    String show(String number, Map<String, Object> model) {
        model.put("policy", service.find(number));
        return "policy-details";
    }
}

// [@RestController] returns data – Spring turns it into JSON
record PolicyDto(String number, BigDecimal yearlyPremium) {}

class PolicyApiController {
    private final PolicyService service;

    PolicyApiController(PolicyService service) {
        this.service = service;
    }

    // [@GetMapping("/api/policies")]
    List<PolicyDto> active() {
        return service.activePolicies().stream()
                .map(p -> new PolicyDto(p.number(), p.yearlyPremium()))
                .toList();
    }
}

// ---- View: presentation only   [templates/policy-details.html] ----
String render(String viewName, Map<String, Object> model) {
    return switch (viewName) {
        case "policy-details" -> {
            Policy p = (Policy) model.get("policy");
            yield "<h1>Policy " + p.number() + "</h1><p>" + p.customer() + ": " + p.yearlyPremium() + " EUR</p>";
        }
        default -> throw new IllegalArgumentException("Unknown view " + viewName);
    };
}

void main() {
    // What Spring's IoC container does at startup: create and wire the beans.
    var repository = new PolicyRepository();
    var service = new PolicyService(repository);
    var pages = new PolicyPageController(service);
    var api = new PolicyApiController(service);

    // GET /policies/KFZ-1001 – server-side rendered page
    Map<String, Object> model = new HashMap<>();
    String view = pages.show("KFZ-1001", model);
    IO.println(render(view, model));

    // GET /api/policies – JSON for an Angular front end
    IO.println(api.active());

    // GET /policies/XX-0 – the service throws, an error handler would pick an error view / 404
    try {
        pages.show("XX-0", new HashMap<>());
    } catch (PolicyNotFoundException e) {
        IO.println("404: " + e.getMessage());
    }
}
