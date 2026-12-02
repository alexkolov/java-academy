// The classic form: a public class named like the file, with a static main method.
public class Main {

    public static void main(String[] args) {
        Customer ada = new Customer("Ada Lovelace", 1815);
        Customer alan = new Customer("Alan Turing", 1912);

        IO.println(ada.greeting());
        IO.println(alan.greeting());

        // System.out.println is the older way to print – you'll see it in most existing code.
        System.out.println("Arguments passed to main: " + args.length);
    }
}
