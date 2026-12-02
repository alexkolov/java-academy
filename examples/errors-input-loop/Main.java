public class Main {

    static int readNumberOfPersons() {
        while (true) {
            String line = IO.readln("Number of insured persons: ");
            try {
                int persons = Integer.parseInt(line.strip());
                if (persons >= 1) {
                    return persons;
                }
                IO.println("At least one person must be insured.");
            } catch (NumberFormatException e) {
                IO.println("'" + line + "' is not a whole number. Please try again.");
            } finally {
                IO.println("(input checked)");       // runs in every case – even after return
            }
        }
    }

    public static void main(String[] args) {
        int persons = readNumberOfPersons();
        IO.println("Family policy for " + persons + " persons.");
    }
}
