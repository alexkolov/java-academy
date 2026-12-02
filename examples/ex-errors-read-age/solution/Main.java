import java.util.function.Supplier;

public class Main {

    // Reads the age of the policy holder until the input is valid and returns it.
    // input.get() returns the next line the user typed – in main that's IO.readln("Age: ").
    static int readAge(Supplier<String> input) {
        while (true) {
            String line = input.get();
            if (line == null) {
                throw new IllegalStateException("No more input");   // keep this – it stops an endless loop
            }
            try {
                int age = Integer.parseInt(line.strip());
                if (age >= 18 && age <= 120) {
                    return age;
                }
                IO.println("The age must be between 18 and 120.");
            } catch (NumberFormatException e) {
                IO.println("Please enter a whole number.");
            }
        }
    }

    public static void main(String[] args) {
        int age = readAge(() -> IO.readln("Age: "));
        IO.println("Age accepted: " + age);
    }
}
