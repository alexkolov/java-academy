/** Controller: in Spring this class would be annotated with @Controller. */
class AccountController {
    private final AccountService service;

    AccountController(AccountService service) {
        this.service = service;
    }

    // GET /accounts/{number}
    String show(String number, Model model) {
        Account account = service.find(number);
        if (account == null) {
            model.addAttribute("error", "No account with number " + number);
            return "account-not-found";
        }
        model.addAttribute("account", account);
        return "account-details";
    }

    // POST /accounts/{number}/deposit
    String deposit(String number, long amount, Model model) {
        Account account = service.find(number);
        if (account == null) {
            model.addAttribute("error", "No account with number " + number);
            return "account-not-found";
        }
        if (amount <= 0) {
            model.addAttribute("account", account);
            model.addAttribute("error", "Amount must be positive");
            return "deposit-form";
        }
        account.deposit(amount);
        return "redirect:/accounts/" + number;
    }
}
