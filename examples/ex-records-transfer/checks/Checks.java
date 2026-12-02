final class Checks {
    static void define(CheckKit t) {
        t.check("normalizes", () -> {
            Transfer transfer = new Transfer("de89 3704 0044 0532 0130 00", "de02 1203 0000 0000 2020 51", 15000);
            t.expectEquals("DE89370400440532013000", transfer.fromIban(), "fromIban() of \"de89 3704 0044 0532 0130 00\"");
            t.expectEquals("DE02120300000000202051", transfer.toIban(), "toIban() of \"de02 1203 0000 0000 2020 51\"");
        });
        t.check("rejects-invalid", () -> {
            expectRejected(t, () -> new Transfer(null, "DE02120300000000202051", 100), "new Transfer(null, \"DE02…\", 100)");
            expectRejected(t, () -> new Transfer("DE89370400440532013000", "  ", 100), "new Transfer(\"DE89…\", \"  \", 100)");
            expectRejected(t, () -> new Transfer("DE89370400440532013000", "DE02120300000000202051", 0), "a transfer of 0 cents");
            expectRejected(t, () -> new Transfer("DE89370400440532013000", "DE02120300000000202051", -500), "a transfer of -500 cents");
            expectRejected(t, () -> new Transfer("DE89370400440532013000", "de89 3704 0044 0532 0130 00", 100),
                    "a transfer to the same account (only the spelling differs – normalize first, then compare)");
        });
        t.check("reversed", () -> {
            Transfer transfer = new Transfer("DE89370400440532013000", "DE02120300000000202051", 15000);
            Transfer refund = transfer.reversed();
            t.expect(refund != transfer, "reversed() returns the same object – create a new Transfer instead.");
            t.expectEquals(new Transfer("DE02120300000000202051", "DE89370400440532013000", 15000), refund, "transfer.reversed()");
            t.expectEquals("DE89370400440532013000", transfer.fromIban(), "fromIban() of the original after reversed() – it must not change");
        });
        t.check("equality", () -> {
            t.expectEquals(new Transfer("DE89370400440532013000", "DE02120300000000202051", 100),
                    new Transfer("de89 3704 0044 0532 0130 00", "DE02 1203 0000 0000 2020 51", 100),
                    "Two transfers that differ only in IBAN spelling");
        });
    }

    private static void expectRejected(CheckKit t, java.util.function.Supplier<Transfer> action, String what) {
        Transfer result;
        try {
            result = action.get();
        } catch (IllegalArgumentException expected) {
            return;
        }
        t.fail(what + " should throw an IllegalArgumentException but created " + result + ".");
    }
}
