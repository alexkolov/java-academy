import java.util.HashSet;
import java.util.Set;

public class Main {

    public static void main(String[] args) {
        Iban typed = new Iban("de89 3704 0044 0532 0130 00");
        Iban stored = new Iban("DE89370400440532013000");

        IO.println("typed:  " + typed);
        IO.println("stored: " + stored);
        IO.println("equal?  " + typed.equals(stored));

        Set<Iban> blocked = new HashSet<>();
        blocked.add(stored);
        IO.println("blocked? " + blocked.contains(typed));
    }
}
