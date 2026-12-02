import java.util.Optional;

public class Main {

    public static void main(String[] args) {
        CustomerRepository repository = new CustomerRepository();

        Optional<Customer> found = repository.findById("K-1");
        Optional<Customer> missing = repository.findById("K-9");
        IO.println(found);
        IO.println(missing);
        IO.println("K-9 present? " + missing.isPresent());

        // orElse: a fallback value
        String name = missing.map(customer -> customer.name()).orElse("unknown customer");
        IO.println("K-9: " + name);

        // map with a lambda: transform the value if there is one
        String email = repository.findById("K-2")
                .map(customer -> customer.email())     // Alan has no e-mail: map turns null into empty
                .orElse("no e-mail on file");
        IO.println("K-2: " + email);

        // orElseThrow: "it must exist" – typical in a service
        Customer ada = repository.findById("K-1")
                .orElseThrow(() -> new IllegalArgumentException("No customer K-1"));
        IO.println("Hello, " + ada.name());

        try {
            repository.findById("K-9").orElseThrow(() -> new IllegalArgumentException("No customer K-9"));
        } catch (IllegalArgumentException e) {
            IO.println("Error: " + e.getMessage());
        }
    }
}
