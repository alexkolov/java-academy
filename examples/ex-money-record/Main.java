import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        Money premium = Money.of("412.5", "EUR");
        Money fee = Money.of("7.95", "EUR");
        System.out.println(premium);
        System.out.println(premium.plus(fee));
        System.out.println(premium.times(new BigDecimal("0.19")));   // insurance tax 19 %
    }
}
