public class Policy {
    // Fields: every Policy object has its own copy of them.
    final String number;          // final: set once in the constructor, never changed
    final String holder;
    long monthlyPremiumCents;     // not final: may change later

    // Constructor: runs once for every "new Policy(...)".
    Policy(String number, String holder, long monthlyPremiumCents) {
        this.number = number;     // this.number is the field, number is the parameter
        this.holder = holder;
        this.monthlyPremiumCents = monthlyPremiumCents;
    }

    // A second constructor with a default premium – it delegates to the first one.
    Policy(String number, String holder) {
        this(number, holder, 2500);
    }

    long yearlyPremiumCents() {
        return monthlyPremiumCents * 12;
    }

    String describe() {
        return number + " for " + holder + ": " + monthlyPremiumCents / 100 + "."
                + "%02d".formatted(monthlyPremiumCents % 100) + " EUR per month";
    }
}
