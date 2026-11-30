import java.math.BigDecimal;
import java.math.RoundingMode;

/** Yearly car insurance premium depending on the driver's age. */
final class Premium {
    private Premium() {}

    /**
     * Rules from the product department:
     * - drivers must be at least 18 – otherwise IllegalArgumentException
     * - 18 to 24 years: 25 % surcharge
     * - 25 to 64 years: the base premium
     * - 65 years and older: 10 % discount
     * - the result is rounded to cents (HALF_UP)
     */
    static BigDecimal yearly(BigDecimal base, int age) {
        if (age < 18) {
            throw new IllegalArgumentException("Drivers must be at least 18, was " + age);
        }
        BigDecimal factor;
        if (age < 25) {
            factor = new BigDecimal("1.25");
        } else if (age >= 65) {
            factor = new BigDecimal("0.90");
        } else {
            factor = BigDecimal.ONE;
        }
        return base.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }
}
