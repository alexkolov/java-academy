import java.math.BigDecimal;

final class Checks {
    private static PolicyRequest ada() {
        return new PolicyRequest("Ada", new BigDecimal("420.00"));
    }

    static void define(CheckKit t) {
        t.check("create-201", () -> {
            var controller = new PolicyController();
            Response first = controller.create(ada());
            t.expectEquals(201, first.status(), "Status of the first POST");
            t.expectEquals("/policies/P-1", first.location(), "Location of the first POST");
            t.expect(first.body() instanceof Policy p && p.number().equals("P-1") && p.holder().equals("Ada"),
                    "The body of a 201 should be the created Policy (number P-1, holder Ada), was " + first.body());
            t.expectEquals("/policies/P-2", controller.create(ada()).location(), "Location of the second POST");
        });
        t.check("get-200-404", () -> {
            var controller = new PolicyController();
            controller.create(ada());
            Response found = controller.get("P-1");
            t.expectEquals(200, found.status(), "GET of an existing policy");
            t.expect(found.body() instanceof Policy p && p.holder().equals("Ada"),
                    "GET /policies/P-1 should return the policy as body, was " + found.body());
            t.expectEquals(404, controller.get("P-99").status(), "GET of a missing policy");
        });
        t.check("validation-400", () -> {
            var controller = new PolicyController();
            t.expectEquals(400, controller.create(new PolicyRequest("  ", new BigDecimal("420.00"))).status(), "POST with a blank holder");
            t.expectEquals(400, controller.create(new PolicyRequest(null, new BigDecimal("420.00"))).status(), "POST without a holder");
            t.expectEquals(400, controller.create(new PolicyRequest("Ada", null)).status(), "POST without a premium");
            t.expectEquals(400, controller.create(new PolicyRequest("Ada", BigDecimal.ZERO)).status(), "POST with premium 0");
            t.expectEquals("/policies/P-1", controller.create(ada()).location(),
                    "Location of the first valid POST after invalid ones (invalid requests must not use up numbers)");
        });
        t.check("delete-204-404", () -> {
            var controller = new PolicyController();
            controller.create(ada());
            t.expectEquals(204, controller.delete("P-1").status(), "DELETE of an existing policy");
            t.expectEquals(404, controller.get("P-1").status(), "GET after DELETE");
            t.expectEquals(404, controller.delete("P-1").status(), "Second DELETE of the same policy");
        });
    }
}
