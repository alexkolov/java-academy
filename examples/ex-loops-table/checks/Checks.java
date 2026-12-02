final class Checks {
    static void define(CheckKit t) {
        t.check("table-3", () -> {
            String output = t.captureOutput("", () -> t.call("printTable", 3));
            t.expect(!output.isBlank(), "printTable(3) prints nothing yet.");
            t.expectOutput("1 2 3\n2 4 6\n3 6 9", output);
        });
        t.check("table-sizes", () -> {
            t.expectOutput("1", t.captureOutput("", () -> t.call("printTable", 1)));
            t.expectOutput("1 2 3 4 5\n2 4 6 8 10\n3 6 9 12 15\n4 8 12 16 20\n5 10 15 20 25",
                t.captureOutput("", () -> t.call("printTable", 5)));
        });
        t.check("triangle", () -> {
            String output = t.captureOutput("", () -> t.call("printTriangle", 3));
            t.expect(!output.isBlank(), "printTriangle(3) prints nothing yet.");
            t.expectOutput("*\n**\n***", output);
            t.expectOutput("*\n**\n***\n****\n*****", t.captureOutput("", () -> t.call("printTriangle", 5)));
        });
    }
}
