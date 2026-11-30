final class Checks {
    static void define(CheckKit t) {
        t.check("show-found", () -> {
            var service = new AccountService();
            var model = new Model();
            String view = new AccountController(service).show("DE01", model);
            t.expectEquals("account-details", view, "View name for an existing account");
            t.expect(model.getAttribute("account") == service.find("DE01"),
                    "The model should contain the account under the name \"account\" – got " + model + ".");
        });
        t.check("show-missing", () -> {
            var model = new Model();
            String view = new AccountController(new AccountService()).show("XX99", model);
            t.expectEquals("account-not-found", view, "View name for an unknown account");
            t.expectEquals("No account with number XX99", model.getAttribute("error"), "Attribute \"error\"");
        });
        t.check("deposit-redirect", () -> {
            var service = new AccountService();
            var model = new Model();
            String view = new AccountController(service).deposit("DE02", 300, model);
            t.expectEquals("redirect:/accounts/DE02", view, "View name after a successful deposit");
            t.expectEquals(1500L, service.find("DE02").balance(), "Balance of DE02 after depositing 300 EUR (was 1200)");
        });
        t.check("deposit-invalid", () -> {
            var service = new AccountService();
            var model = new Model();
            String view = new AccountController(service).deposit("DE01", 0, model);
            t.expectEquals("deposit-form", view, "View name for an invalid amount");
            t.expectEquals("Amount must be positive", model.getAttribute("error"), "Attribute \"error\"");
            t.expect(model.getAttribute("account") == service.find("DE01"),
                    "Show the form again with the account in the model (attribute \"account\") – got " + model + ".");
            t.expectEquals(500L, service.find("DE01").balance(), "Balance of DE01 must stay unchanged");
        });
    }
}
