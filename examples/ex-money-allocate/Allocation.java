import java.math.BigDecimal;
import java.util.List;

/** Splits an amount in euros into equal parts whose sum is exactly the original amount. */
final class Allocation {
    private Allocation() {}

    static List<BigDecimal> split(BigDecimal amount, int parts) {
        // TODO 1: throw an IllegalArgumentException if parts < 1 or the amount is negative
        // TODO 2: work in cents: amount.movePointRight(2).longValueExact()
        // TODO 3: every part gets cents / parts; the first (cents % parts) parts get one cent more
        // TODO 4: turn cents back into euros with scale 2: BigDecimal.valueOf(cents, 2)
        return List.of();
    }
}
