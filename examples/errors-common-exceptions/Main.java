import java.util.List;

public class Main {

    public static void main(String[] args) {
        String holder = null;
        List<String> policies = List.of("P-1001", "P-1002");
        int claims = 0;

        IO.println("Everything fine so far.");

        // Remove the // in front of ONE line, run, and read the stack trace. Then put it back.
        // IO.println(holder.length());              // NullPointerException
        // IO.println(Integer.parseInt("12,50"));    // NumberFormatException
        // IO.println(1000 / claims);                // ArithmeticException: / by zero
        // IO.println(policies.get(2));              // IndexOutOfBoundsException

        IO.println("Done: " + policies.size() + " policies, " + claims + " claims.");
    }
}
