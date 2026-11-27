final class Checks {
    static void define(CheckKit t) {
        t.check("first-line", () -> {
            var lines = t.lines(t.runMain());
            t.expect(!lines.isEmpty(), "main prints nothing yet.");
            t.expectEquals("Hello, Java!", lines.getFirst(), "First line");
        });
        t.check("two-lines", () -> {
            t.expectOutput("Hello, Java!\nI am learning Java 25.", t.runMain());
        });
        t.check("greet", () -> {
            t.expectEquals("Hello, Ada!", t.call("greet", "Ada"), "greet(\"Ada\")");
            t.expectEquals("Hello, Linus!", t.call("greet", "Linus"), "greet(\"Linus\")");
        });
    }
}
