import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

final class Checks {
    static void define(CheckKit t) {
        t.check("is-proxy", () -> {
            var target = new InMemoryAccountService();
            AccountService audited = AuditProxy.audited(AccountService.class, target, new ArrayList<>());
            t.expect(audited != target,
                    "audited(...) returns the target itself – create a proxy with Proxy.newProxyInstance(...) and return it.");
            t.expect(audited != null && Proxy.isProxyClass(audited.getClass()),
                    "audited(...) should return a JDK dynamic proxy created with Proxy.newProxyInstance(...).");
        });
        t.check("delegates", () -> {
            AccountService accounts = AuditProxy.audited(AccountService.class, new InMemoryAccountService(), new ArrayList<>());
            t.expectEquals(new BigDecimal("500.00"), accounts.balance("DE01"), "balance(\"DE01\") through the proxy");
            accounts.transfer("DE01", "DE02", new BigDecimal("100.00"));
            t.expectEquals(new BigDecimal("180.00"), accounts.balance("DE02"),
                    "balance(\"DE02\") after transferring 100.00 – the proxy must call the real method and return its result");
        });
        t.check("logs-calls", () -> {
            List<String> log = new ArrayList<>();
            AccountService accounts = AuditProxy.audited(AccountService.class, new InMemoryAccountService(), log);
            accounts.balance("DE01");
            accounts.transfer("DE01", "DE02", new BigDecimal("100.00"));
            t.expectEquals(List.of("balance(DE01) -> 500.00", "transfer(DE01, DE02, 100.00) -> ok"), log,
                    "Audit log after balance(DE01) and transfer(DE01, DE02, 100.00) – one entry per call,"
                            + " void methods end with \"-> ok\"");
        });
        t.check("logs-failures", () -> {
            List<String> log = new ArrayList<>();
            AccountService accounts = AuditProxy.audited(AccountService.class, new InMemoryAccountService(), log);
            try {
                accounts.transfer("DE02", "DE01", new BigDecimal("999.00"));
                t.fail("transfer(DE02, DE01, 999.00) should throw the IllegalStateException of the real service.");
            } catch (IllegalStateException e) {
                t.expectEquals("Insufficient funds", e.getMessage(), "Message of the exception the caller sees");
            } catch (RuntimeException e) {
                t.fail("The caller got a " + e.getClass().getSimpleName() + " instead of the original IllegalStateException."
                        + " Catch InvocationTargetException and rethrow e.getCause().");
            }
            t.expectEquals(List.of("transfer(DE02, DE01, 999.00) -> failed: Insufficient funds"), log,
                    "Audit log after a failed transfer – failures are logged too, as \"-> failed: <message>\"");
        });
    }
}
