import java.lang.reflect.Modifier;

final class Checks {
    static void define(CheckKit t) {
        t.check("constructor", () -> {
            Policy p = new Policy("P-1001", "Ada", 4250);
            t.expect(p.number != null,
                    "number is still null after new Policy(\"P-1001\", \"Ada\", 4250) – write this.number = number; in the constructor.");
            t.expectEquals("P-1001", p.number, "number");
            t.expectEquals("Ada", p.holder, "holder");
            t.expectEquals(4250L, p.monthlyPremiumCents, "monthlyPremiumCents");
        });
        t.check("default-premium", () -> {
            Policy p = new Policy("P-1002", "Alan");
            t.expect(p.number != null,
                    "new Policy(\"P-1002\", \"Alan\") leaves the fields empty – call this(number, holder, 2500) in the second constructor.");
            t.expectEquals("P-1002", p.number, "number");
            t.expectEquals("Alan", p.holder, "holder");
            t.expectEquals(2500L, p.monthlyPremiumCents, "monthlyPremiumCents with the default premium");
        });
        t.check("yearly", () -> {
            t.expectEquals(51000L, new Policy("P-1", "Ada", 4250).yearlyPremiumCents(), "yearlyPremiumCents() for 4250 cents per month");
            t.expectEquals(30000L, new Policy("P-2", "Alan").yearlyPremiumCents(), "yearlyPremiumCents() with the default premium");
        });
        t.check("final-fields", () -> {
            t.expect(Modifier.isFinal(Policy.class.getDeclaredField("number").getModifiers()),
                    "number should be final – a policy number never changes.");
            t.expect(Modifier.isFinal(Policy.class.getDeclaredField("holder").getModifiers()),
                    "holder should be final too.");
            t.expect(!Modifier.isFinal(Policy.class.getDeclaredField("monthlyPremiumCents").getModifiers()),
                    "Leave monthlyPremiumCents non-final – the premium may change.");
        });
    }
}
