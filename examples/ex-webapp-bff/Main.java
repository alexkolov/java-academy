import java.math.BigDecimal;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        AccountClient accounts = customerId -> List.of(
                new Account("DE89370400440532013000", "Girokonto", new BigDecimal("2450.10"), "EUR", "Köln", "2019-04-01"),
                new Account("DE12500105170648489890", "Tagesgeld", new BigDecimal("10000.00"), "EUR", "Köln", "2021-09-15"));
        PolicyClient policies = customerId -> List.of(
                new Policy("P-1", "Hausrat", new BigDecimal("89.90"), "ACTIVE", "2024-01-01", "HR-24"),
                new Policy("P-2", "Kfz", new BigDecimal("612.40"), "ACTIVE", "2025-03-01", "KFZ-25"),
                new Policy("P-3", "Haftpflicht", new BigDecimal("59.00"), "CANCELLED", "2020-01-01", "PH-20"));
        PolicyClient brokenPolicies = customerId -> {
            throw new IllegalStateException("503 Service Unavailable");
        };

        System.out.println(new DashboardBff(accounts, policies).dashboard("42"));
        System.out.println(new DashboardBff(accounts, brokenPolicies).dashboard("42"));
    }
}
