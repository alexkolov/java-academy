import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

final class Checks {
    static void define(CheckKit t) {
        t.check("to-string", () -> {
            t.expectEquals("DE89 3704 0044 0532 0130 00", new Iban("de89370400440532013000").toString(),
                    "new Iban(\"de89370400440532013000\").toString() – return grouped()");
        });
        t.check("equals", () -> {
            Iban a = new Iban("DE89 3704 0044 0532 0130 00");
            Iban b = new Iban("de89370400440532013000");
            Iban other = new Iban("DE02 1203 0000 0000 2020 51");
            t.expect(a.equals(b), "Two Iban objects with the same value should be equal – compare the value fields in equals.");
            t.expect(b.equals(a), "equals must work in both directions: b.equals(a) is false.");
            t.expect(!a.equals(other), "Two different IBANs must not be equal.");
            t.expect(!a.equals(null), "a.equals(null) must return false, not throw an exception.");
            t.expect(!a.equals("DE89370400440532013000"), "An Iban is never equal to a String, even with the same text.");
        });
        t.check("hash-code", () -> {
            Iban a = new Iban("DE89 3704 0044 0532 0130 00");
            Iban b = new Iban("de89370400440532013000");
            t.expectEquals(a.hashCode(), b.hashCode(),
                    "hashCode() of two equal IBANs – equal objects need the same hash code (try Objects.hash(value))");
        });
        t.check("hash-set", () -> {
            Set<Iban> blocked = new HashSet<>();
            blocked.add(new Iban("DE89370400440532013000"));
            t.expect(blocked.contains(new Iban("de89 3704 0044 0532 0130 00")),
                    "A HashSet doesn't find an equal Iban – it needs both equals and hashCode.");
            Map<Iban, String> owners = new HashMap<>();
            owners.put(new Iban("DE02120300000000202051"), "Ada");
            owners.put(new Iban("de02 1203 0000 0000 2020 51"), "Ada Lovelace");
            t.expectEquals(1, owners.size(), "Size of a HashMap after putting the same IBAN twice");
        });
    }
}
