import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        // A yearly premium of 100.00 EUR paid in 3 instalments:
        System.out.println(Allocation.split(new BigDecimal("100.00"), 3));
        // A monthly premium plan:
        System.out.println(Allocation.split(new BigDecimal("1000.00"), 12));
    }
}
