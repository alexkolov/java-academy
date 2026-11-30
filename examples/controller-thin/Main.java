// The same feature twice: a fat controller, and a thin controller with a service.

record QuoteRequest(String customer, String ageParameter, String insuredSumParameter) {}

// ---- Fat: HTTP handling and business rules mixed in one method ----
class FatQuoteController {
    // [@GetMapping("/quote")]
    String quote(QuoteRequest request, Map<String, Object> model) {
        int age = Integer.parseInt(request.ageParameter());
        BigDecimal insuredSum = new BigDecimal(request.insuredSumParameter());
        if (age < 18) {                                       // business rule
            model.put("error", "Customers must be at least 18");
            return "quote-form";
        }
        BigDecimal rate = age < 25 ? new BigDecimal("0.0040") : new BigDecimal("0.0025");  // tariff
        BigDecimal premium = insuredSum.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        model.put("premium", premium);
        return "quote";
    }
}

// ---- Thin: the controller translates, the service decides ----
class TooYoungException extends RuntimeException {
    TooYoungException() {
        super("Customers must be at least 18");
    }
}

class PremiumService {                                         // [@Service]
    BigDecimal yearlyPremium(int age, BigDecimal insuredSum) {
        if (age < 18) {
            throw new TooYoungException();
        }
        BigDecimal rate = age < 25 ? new BigDecimal("0.0040") : new BigDecimal("0.0025");
        return insuredSum.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
}

class QuoteController {                                        // [@Controller]
    private final PremiumService premiumService;

    QuoteController(PremiumService premiumService) {
        this.premiumService = premiumService;
    }

    // [@GetMapping("/quote")] – Spring would convert age and insuredSum for us
    String quote(QuoteRequest request, Map<String, Object> model) {
        int age = Integer.parseInt(request.ageParameter());                  // 1. read input
        BigDecimal insuredSum = new BigDecimal(request.insuredSumParameter());
        try {
            model.put("premium", premiumService.yearlyPremium(age, insuredSum)); // 2. one service call
            return "quote";                                                  // 3. choose the view
        } catch (TooYoungException e) {
            model.put("error", e.getMessage());
            return "quote-form";
        }
    }
}

void main() {
    var request = new QuoteRequest("Ada", "22", "100000");

    Map<String, Object> fatModel = new HashMap<>();
    IO.println("fat:  " + new FatQuoteController().quote(request, fatModel) + " " + fatModel);

    var service = new PremiumService();
    Map<String, Object> thinModel = new HashMap<>();
    IO.println("thin: " + new QuoteController(service).quote(request, thinModel) + " " + thinModel);

    // The payoff: a nightly batch job reuses the rules without any HTTP.
    IO.println("batch: renewal premium for age 40 = " + service.yearlyPremium(40, new BigDecimal("250000")));
}
