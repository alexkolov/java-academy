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
            // TODO 1: catch the NumberFormatException for input like "abc" or "4 2",
            //         print "Please enter a whole number." and ask again.
            // TODO 2: only accept ages from 18 to 120. Otherwise print
            //         "The age must be between 18 and 120." and ask again.
            return Integer.parseInt(line.strip());
        }
    }

    public static void main(String[] args) {
        int age = readAge(() -> IO.readln("Age: "));
        IO.println("Age accepted: " + age);
    }
}
