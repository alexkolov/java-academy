public class Main {

    public static void main(String[] args) {
        Policy a = new Policy(" p-1001 ", "Ada Lovelace", 4250);
        Policy b = new Policy("P-1001", "Ada Lovelace", 4250);

        IO.println(a);                                   // generated toString()
        IO.println(a.number() + " / " + a.holder());     // generated accessors – no "get"
        IO.println("Yearly: " + a.yearlyPremiumCents());
        IO.println("equal? " + a.equals(b));             // generated equals() compares all components

        // Records are immutable. To "change" one, create a new one:
        Policy raised = new Policy(a.number(), a.holder(), 4500);
        IO.println(raised);

        // new Policy("", "Alan Turing", 1000);   // remove the // – the compact constructor refuses
    }
}
