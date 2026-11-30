// A mini MVC application without a framework – the same roles Spring Web MVC gives you.

// ---- Model: the data and the business rules ----
record Quote(String customer, int age, int premium) {}

class PremiumService {
    Quote quote(String customer, int age) {
        int premium = age < 25 ? 450 : 300;      // yearly car insurance premium in EUR
        return new Quote(customer, age, premium);
    }
}

// ---- Views: only presentation, no logic ----
class QuoteView {
    String render(Quote quote) {
        return "<h1>Your quote</h1><p>" + quote.customer() + ", age " + quote.age()
                + ": " + quote.premium() + " EUR per year</p>";
    }
}

class ErrorView {
    String render(String message) {
        return "<h1>Sorry</h1><p class=\"error\">" + message + "</p>";
    }
}

// ---- Controller: reads the request, asks the model, chooses the view ----
class QuoteController {
    private final PremiumService service = new PremiumService();
    private final QuoteView quoteView = new QuoteView();
    private final ErrorView errorView = new ErrorView();

    String handle(String customer, String ageParameter) {
        int age;
        try {
            age = Integer.parseInt(ageParameter);
        } catch (NumberFormatException e) {
            return errorView.render("Age must be a number, not '" + ageParameter + "'.");
        }
        if (age < 18) {
            return errorView.render("You must be at least 18 to insure a car.");
        }
        Quote quote = service.quote(customer, age);
        return quoteView.render(quote);
    }
}

// ---- Front controller: one entry point that routes every request (Spring: DispatcherServlet) ----
final QuoteController quoteController = new QuoteController();

String dispatch(String path, String customer, String age) {
    if (path.equals("/quote")) {
        return quoteController.handle(customer, age);
    }
    return "<h1>404 Not Found</h1>";
}

void main() {
    IO.println(dispatch("/quote", "Ada", "22"));
    IO.println(dispatch("/quote", "Linus", "41"));
    IO.println(dispatch("/quote", "Tim", "sixteen"));
    IO.println(dispatch("/claims", "Ada", "22"));
}
