final class Checks {
    static void define(CheckKit t) {
        t.check("total", () -> {
            t.expectEquals(69, t.call("total", new int[] {12, 8, 15, 9, 11, 14}), "total({12, 8, 15, 9, 11, 14})");
            t.expectEquals(0, t.call("total", new int[0]), "total({}) – an empty array");
        });
        t.check("highest", () -> {
            t.expectEquals(15, t.call("highest", new int[] {12, 8, 15, 9, 11, 14}), "highest({12, 8, 15, 9, 11, 14})");
            t.expectEquals(42, t.call("highest", new int[] {42}), "highest({42})");
            t.expectEquals(-2, t.call("highest", new int[] {-5, -2, -9}), "highest({-5, -2, -9}) – did you start with 0 instead of claims[0]?");
        });
        t.check("last", () -> {
            t.expectEquals(14, t.call("last", new int[] {12, 8, 15, 9, 11, 14}), "last({12, 8, 15, 9, 11, 14})");
            t.expectEquals(7, t.call("last", new int[] {7}), "last({7})");
        });
    }
}
