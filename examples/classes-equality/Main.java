import java.util.HashSet;
import java.util.Set;

public class Main {

    public static void main(String[] args) {
        CustomerNumber a = new CustomerNumber("4711");
        CustomerNumber b = new CustomerNumber("4711");

        IO.println("a        = " + a);            // calls toString()
        IO.println("a == b      " + (a == b));    // identity: two different objects
        IO.println("a.equals(b) " + a.equals(b)); // equality: same value

        Set<CustomerNumber> known = new HashSet<>();
        known.add(a);
        IO.println("Set contains b? " + known.contains(b));

        // Try it: comment out hashCode() in CustomerNumber.java and run again.
        // Then comment out equals() as well and compare the output.
    }
}
