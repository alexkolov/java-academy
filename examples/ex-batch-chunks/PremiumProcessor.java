import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Processes one line of the premium adjustment file: "policyNumber;status;premium".
 * ACTIVE policies get a 2 % adjustment, CANCELLED ones are filtered (null), anything else is invalid.
 */
public class PremiumProcessor {
    private static final BigDecimal FACTOR = new BigDecimal("1.02");

    /** Returns the adjusted premium, or null to filter the line; throws InvalidRecordException for bad data. */
    public AdjustedPremium process(String line) {
        String[] fields = line.split(";");
        if (fields.length != 3) {
            throw new InvalidRecordException("Expected 3 fields: " + line);
        }
        BigDecimal premium;
        try {
            premium = new BigDecimal(fields[2]);
        } catch (NumberFormatException e) {
            throw new InvalidRecordException("Invalid premium: " + line);
        }
        return switch (fields[1]) {
            case "ACTIVE" -> new AdjustedPremium(fields[0], premium.multiply(FACTOR).setScale(2, RoundingMode.HALF_EVEN));
            case "CANCELLED" -> null;
            default -> throw new InvalidRecordException("Unknown status: " + line);
        };
    }
}
