final class Checks {
    static void define(CheckKit t) {
        t.check("amount", () -> {
            t.expectEquals("1,234.50 EUR", t.call("amount", 1234.5), "amount(1234.5) – try \"%,.2f EUR\".formatted(value)");
            t.expectEquals("7.00 EUR", t.call("amount", 7.0), "amount(7.0)");
        });
        t.check("row", () -> {
            t.expectEquals("Car           480.00", t.call("row", "Car", 480.0), "row(\"Car\", 480) – \"%-10s%10.2f\" pads both parts to 10 characters");
            t.expectEquals("Household      89.90", t.call("row", "Household", 89.9), "row(\"Household\", 89.9)");
        });
        t.check("initials", () -> {
            t.expectEquals("A.L.", t.call("initials", "Ada", "Lovelace"), "initials(\"Ada\", \"Lovelace\") – append charAt(0) and '.' for each name");
            t.expectEquals("G.H.", t.call("initials", "Grace", "Hopper"), "initials(\"Grace\", \"Hopper\")");
        });
        t.check("letter", () -> {
            t.expectEquals("Dear Ada Lovelace,\nyour policy KFZ-0042 is renewed.\nNew premium: 1,234.50 EUR\n",
                    t.call("letter", "Ada Lovelace", "KFZ-0042", 1234.5),
                    "letter(\"Ada Lovelace\", \"KFZ-0042\", 1234.5) – three lines, each ending with a line break; put the closing \"\"\" on its own line");
            t.expectEquals("Dear Grace Hopper,\nyour policy HR-7 is renewed.\nNew premium: 89.90 EUR\n",
                    t.call("letter", "Grace Hopper", "HR-7", 89.9), "letter(\"Grace Hopper\", \"HR-7\", 89.9)");
        });
    }
}
