import java.math.BigDecimal;
import java.util.List;

final class Checks {
    static void define(CheckKit t) {
        t.check("even-split", () -> t.expectEquals(
                List.of("2.50", "2.50", "2.50", "2.50"),
                plain(Allocation.split(new BigDecimal("10.00"), 4)),
                "split(10.00, 4)"));
        t.check("remainder", () -> {
            t.expectEquals(List.of("33.34", "33.33", "33.33"),
                    plain(Allocation.split(new BigDecimal("100.00"), 3)), "split(100.00, 3)");
            t.expectEquals(List.of("0.03", "0.02"),
                    plain(Allocation.split(new BigDecimal("0.05"), 2)), "split(0.05, 2)");
        });
        t.check("exact-sum", () -> {
            for (int parts = 1; parts <= 12; parts++) {
                BigDecimal amount = new BigDecimal("1000.01");
                List<BigDecimal> result = Allocation.split(amount, parts);
                t.expectEquals(parts, result.size(), "Number of parts for split(1000.01, " + parts + ")");
                BigDecimal sum = result.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
                t.expect(sum.compareTo(amount) == 0,
                        "split(1000.01, " + parts + ") adds up to " + sum + " – a cent got lost or was invented.");
            }
        });
        t.check("invalid", () -> {
            expectRejected(t, new BigDecimal("10.00"), 0);
            expectRejected(t, new BigDecimal("-5.00"), 2);
        });
    }

    private static List<String> plain(List<BigDecimal> values) {
        return values.stream().map(BigDecimal::toPlainString).toList();
    }

    private static void expectRejected(CheckKit t, BigDecimal amount, int parts) {
        List<BigDecimal> result;
        try {
            result = Allocation.split(amount, parts);
        } catch (IllegalArgumentException expected) {
            return;
        }
        t.fail("split(" + amount + ", " + parts + ") should throw an IllegalArgumentException but returned " + result + ".");
    }
}
