import java.math.BigDecimal;
import java.time.LocalDate;

final class Checks {
    static final LocalDate IN_COVERAGE = LocalDate.of(2026, 3, 14);

    static void define(CheckKit t) {
        t.check("unknown-policy", () -> expectRejected(t, "XX-0", IN_COVERAGE, "100", "No policy with number XX-0"));
        t.check("inactive-policy", () -> expectRejected(t, "HR-1002", LocalDate.of(2025, 5, 1), "100",
                "Policy HR-1002 is not active"));
        t.check("positive-amount", () -> {
            expectRejected(t, "HR-1001", IN_COVERAGE, "0", "Amount must be positive");
            expectRejected(t, "HR-1001", IN_COVERAGE, "-50.00", "Amount must be positive");
        });
        t.check("coverage-period", () -> {
            expectRejected(t, "HR-1001", LocalDate.of(2025, 12, 31), "100", "Damage date is outside the coverage period");
            expectRejected(t, "HR-1001", LocalDate.of(2027, 1, 1), "100", "Damage date is outside the coverage period");
            var service = new ClaimService(new PolicyRepository(), new ClaimRepository());
            t.expect(service.report("HR-1001", LocalDate.of(2026, 12, 31), new BigDecimal("100")) != null,
                    "A damage on the last day of the coverage period (2026-12-31) is still covered.");
        });
        t.check("status-and-save", () -> {
            var claims = new ClaimRepository();
            var service = new ClaimService(new PolicyRepository(), claims);
            Claim small = service.report("HR-1001", IN_COVERAGE, new BigDecimal("10000"));
            t.expect(small != null, "report(...) must return the saved claim, not null.");
            Claim big = service.report("HR-1001", IN_COVERAGE, new BigDecimal("10000.01"));
            t.expectEquals(ClaimStatus.OPEN, small.status(), "Status for exactly 10000 EUR");
            t.expectEquals(ClaimStatus.IN_REVIEW, big.status(), "Status for 10000.01 EUR");
            t.expectEquals("CL-1", small.id(), "Id of the first claim (use claims.nextId())");
            t.expectEquals(2, claims.findAll().size(), "Number of claims saved in the ClaimRepository");
            t.expectEquals("HR-1001", small.policyNumber(), "Policy number of the claim");
        });
    }

    static void expectRejected(CheckKit t, String policy, LocalDate date, String amount, String message) {
        var claims = new ClaimRepository();
        var service = new ClaimService(new PolicyRepository(), claims);
        try {
            service.report(policy, date, new BigDecimal(amount));
        } catch (ClaimException e) {
            t.expectEquals(message, e.getMessage(), "Message of the ClaimException for " + policy + ", " + date + ", " + amount);
            t.expectEquals(0, claims.findAll().size(), "A rejected claim must not be saved");
            return;
        }
        t.fail("report(\"" + policy + "\", " + date + ", " + amount + ") should throw a ClaimException with the message \""
                + message + "\".");
    }
}
