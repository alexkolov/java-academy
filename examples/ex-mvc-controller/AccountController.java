/** Controller: in Spring this class would be annotated with @Controller. */
class AccountController {
    private final AccountService service;

    AccountController(AccountService service) {
        this.service = service;
    }

    // GET /accounts/{number}
    String show(String number, Model model) {
        // TODO 1: find the account with service.find(number)
        // TODO 2: found     -> add it as attribute "account", return the view name "account-details"
        //         not found -> add attribute "error" with the text "No account with number <number>",
        //                      return the view name "account-not-found"
        return "";
    }

    // POST /accounts/{number}/deposit
    String deposit(String number, long amount, Model model) {
        // TODO 3: unknown account -> same as in show: attribute "error", view "account-not-found"
        // TODO 4: amount <= 0     -> attribute "account" (the account) and attribute "error" with the text
        //                           "Amount must be positive", return the view "deposit-form" (show the form again)
        // TODO 5: otherwise deposit the amount and return "redirect:/accounts/" + number  (Post-Redirect-Get)
        return "";
    }
}
