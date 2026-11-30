import java.util.Map;

final class Checks {
    static void define(CheckKit t) {
        t.check("escape", () -> {
            t.expectEquals("&lt;b&gt;Bob&lt;/b&gt;", t.call("escape", "<b>Bob</b>"), "escape(\"<b>Bob</b>\")");
            t.expectEquals("Smith &amp; Sons", t.call("escape", "Smith & Sons"), "escape(\"Smith & Sons\")");
            t.expectEquals("&quot;x&quot; &#39;y&#39;", t.call("escape", "\"x\" 'y'"), "escape(\"\\\"x\\\" 'y'\")");
        });
        t.check("placeholders", () -> {
            t.expectEquals("Dear Ada, policy KFZ-1001.",
                    t.call("render", "Dear ${name}, policy ${policy}.", Map.of("name", "Ada", "policy", "KFZ-1001")),
                    "render(\"Dear ${name}, policy ${policy}.\", …)");
            t.expectEquals("Ada and Ada",
                    t.call("render", "${name} and ${name}", Map.of("name", "Ada")),
                    "render(\"${name} and ${name}\", …) – the same key may appear twice");
            t.expectEquals("No placeholders here.",
                    t.call("render", "No placeholders here.", Map.of()),
                    "A template without placeholders stays unchanged");
        });
        t.check("escaped-values", () -> t.expectEquals(
                "<p>Hello &lt;script&gt;alert(1)&lt;/script&gt;</p>",
                t.call("render", "<p>Hello ${name}</p>", Map.of("name", "<script>alert(1)</script>")),
                "Values must be escaped – the template's own HTML stays as it is"));
        t.check("missing", () -> {
            Object result;
            try {
                result = t.call("render", "Dear ${name}, your IBAN is ${iban}.", Map.of("name", "Ada"));
            } catch (IllegalArgumentException expected) {
                return;
            }
            t.fail("A missing value (${iban}) should throw an IllegalArgumentException, but render returned \"" + result + "\".");
        });
    }
}
