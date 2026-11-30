import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Splits an amount in euros into equal parts whose sum is exactly the original amount. */
final class Allocation {
    private Allocation() {}

    static List<BigDecimal> split(BigDecimal amount, int parts) {
        if (parts < 1) {
            throw new IllegalArgumentException("parts must be at least 1, was " + parts);
        }
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("amount must not be negative: " + amount);
        }
        long cents = amount.movePointRight(2).longValueExact();
        long base = cents / parts;
        long remainder = cents % parts;

        List<BigDecimal> result = new ArrayList<>();
        for (int i = 0; i < parts; i++) {
            long share = i < remainder ? base + 1 : base;
            result.add(BigDecimal.valueOf(share, 2));
        }
        return result;
    }
}
