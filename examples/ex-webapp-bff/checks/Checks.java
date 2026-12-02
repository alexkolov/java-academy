import java.math.BigDecimal;
import java.util.List;

final class Checks {
    private static final AccountClient ACCOUNTS = customerId -> List.of(
            new Account("DE89370400440532013000", "Girokonto", new BigDecimal("2450.10"), "EUR", "Köln", "2019-04-01"),
            new Account("DE12 5001 0517 0648 4898 90", "Tagesgeld", new BigDecimal("10000.00"), "EUR", "Köln", "2021-09-15"));

    private static final PolicyClient POLICIES = customerId -> List.of(
            new Policy("P-1", "Hausrat", new BigDecimal("89.90"), "ACTIVE", "2024-01-01", "HR-24"),
            new Policy("P-2", "Kfz", new BigDecimal("612.40"), "ACTIVE", "2025-03-01", "KFZ-25"),
            new Policy("P-3", "Haftpflicht", new BigDecimal("59.00"), "CANCELLED", "2020-01-01", "PH-20"));

    private static final AccountClient ACCOUNTS_DOWN = customerId -> {
        throw new IllegalStateException("account service: 503 Service Unavailable");
    };

    private static final PolicyClient POLICIES_DOWN = customerId -> {
        throw new IllegalStateException("policy service: 503 Service Unavailable");
    };

    private static void expectAmount(CheckKit t, String expected, BigDecimal actual, String what) {
        t.expect(actual != null && actual.compareTo(new BigDecimal(expected)) == 0,
                what + " should be " + expected + ", was " + actual);
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static void define(CheckKit t) {
        t.check("mask-iban", () -> {
            t.expectEquals("DE89 **** 3000", t.callOn("DashboardBff", "maskIban", "DE89370400440532013000"),
                    "maskIban(\"DE89370400440532013000\")");
            t.expectEquals("DE12 **** 9890", t.callOn("DashboardBff", "maskIban", "DE12 5001 0517 0648 4898 90"),
                    "maskIban(\"DE12 5001 0517 0648 4898 90\") – remove the spaces first");
        });
        t.check("shapes-accounts", () -> {
            Dashboard dashboard = new DashboardBff(ACCOUNTS, POLICIES).dashboard("42");
            t.expectEquals(List.of(
                    new Dashboard.AccountTile("DE89 **** 3000", "Girokonto", new BigDecimal("2450.10")),
                    new Dashboard.AccountTile("DE12 **** 9890", "Tagesgeld", new BigDecimal("10000.00"))),
                    dashboard.accounts(), "dashboard.accounts()");
            expectAmount(t, "12450.10", dashboard.totalBalance(), "dashboard.totalBalance()");
        });
        t.check("active-policies", () -> {
            Dashboard dashboard = new DashboardBff(ACCOUNTS, POLICIES).dashboard("42");
            t.expectEquals(List.of(
                    new Dashboard.PolicyTile("P-1", "Hausrat", new BigDecimal("89.90")),
                    new Dashboard.PolicyTile("P-2", "Kfz", new BigDecimal("612.40"))),
                    dashboard.policies(), "dashboard.policies() – only ACTIVE policies, cancelled P-3 is left out");
            expectAmount(t, "702.30", dashboard.totalYearlyPremium(), "dashboard.totalYearlyPremium()");
            t.expectEquals(List.of(), dashboard.unavailable(), "dashboard.unavailable() when every service answers");
        });
        t.check("partial-response", () -> {
            Dashboard withoutPolicies = new DashboardBff(ACCOUNTS, POLICIES_DOWN).dashboard("42");
            t.expectEquals(2, withoutPolicies.accounts().size(),
                    "Number of account tiles when only the policy service fails – the accounts must still be shown");
            expectAmount(t, "12450.10", withoutPolicies.totalBalance(), "totalBalance() when only the policy service fails");
            t.expectEquals(List.of(), withoutPolicies.policies(), "policies() when the policy service fails");
            t.expectEquals(null, withoutPolicies.totalYearlyPremium(),
                    "totalYearlyPremium() when the policy service fails (null = unknown, not 0)");
            t.expectEquals(List.of("policies"), withoutPolicies.unavailable(), "unavailable() when the policy service fails");

            Dashboard nothing = new DashboardBff(ACCOUNTS_DOWN, POLICIES_DOWN).dashboard("42");
            t.expectEquals(List.of("accounts", "policies"), nothing.unavailable(), "unavailable() when both services fail");
            t.expectEquals(null, nothing.totalBalance(), "totalBalance() when the account service fails");
        });
        t.check("parallel-calls", 5000, () -> {
            AccountClient slowAccounts = customerId -> {
                sleep(500);
                return ACCOUNTS.accounts(customerId);
            };
            PolicyClient slowPolicies = customerId -> {
                sleep(500);
                return POLICIES.policies(customerId);
            };
            long start = System.nanoTime();
            Dashboard dashboard = new DashboardBff(slowAccounts, slowPolicies).dashboard("42");
            long millis = (System.nanoTime() - start) / 1_000_000;
            t.expect(dashboard.accounts().size() == 2 && dashboard.policies().size() == 2,
                    "The dashboard with slow services should still contain 2 accounts and 2 active policies.");
            t.expect(millis < 900, "Both services take 500 ms each, the dashboard took " + millis
                    + " ms. Call them in parallel (e.g. with a virtual-thread executor) so the user waits ~500 ms, not ~1000 ms.");
        });
    }
}
