final class Checks {
    static void define(CheckKit t) {
        t.check("exception-class", () -> {
            Class<?> type = t.findClass("InsufficientFundsException");
            t.expect(RuntimeException.class.isAssignableFrom(type),
                    "InsufficientFundsException should extend RuntimeException (an unchecked exception).");
            t.expect(hasMessageConstructor(type),
                    "InsufficientFundsException needs a constructor InsufficientFundsException(String message) that calls super(message).");
        });
        t.check("positive-amount", () -> {
            for (long amount : new long[] {0, -100}) {
                Account account = new Account("DE89370400440532013000", 5000);
                try {
                    account.withdraw(amount);
                    t.fail("withdraw(" + amount + ") should throw an IllegalArgumentException.");
                } catch (IllegalArgumentException e) {
                    t.expectEquals("Amount must be positive", e.getMessage(), "Message for withdraw(" + amount + ")");
                }
                t.expectEquals(5000L, account.balanceCents(), "Balance after the refused withdraw(" + amount + ")");
            }
        });
        t.check("insufficient-funds", () -> {
            Account account = new Account("DE89370400440532013000", 5000);
            try {
                account.withdraw(8000);
                t.fail("withdraw(8000) with a balance of 5000 should throw an InsufficientFundsException.");
            } catch (CheckKit.CheckFailed e) {
                throw e;
            } catch (RuntimeException e) {
                t.expectEquals("InsufficientFundsException", e.getClass().getSimpleName(), "Exception thrown by withdraw(8000)");
                t.expectEquals("Insufficient funds on DE89370400440532013000: balance 5000 cents, requested 8000 cents",
                        e.getMessage(), "Message of the InsufficientFundsException");
            }
            t.expectEquals(5000L, account.balanceCents(), "Balance after the refused withdraw(8000) – check before you subtract");
        });
        t.check("withdraws", () -> {
            Account account = new Account("DE89370400440532013000", 5000);
            account.withdraw(2000);
            account.withdraw(3000);
            t.expectEquals(0L, account.balanceCents(),
                    "Balance after withdrawing 2000 and 3000 from 5000 – the whole balance may be withdrawn");
        });
    }

    private static boolean hasMessageConstructor(Class<?> type) {
        try {
            type.getDeclaredConstructor(String.class);
            return true;
        } catch (NoSuchMethodException e) {
            return false;
        }
    }
}
