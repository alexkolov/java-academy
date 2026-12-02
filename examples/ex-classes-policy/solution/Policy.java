public class Policy {
    final String number;
    final String holder;
    long monthlyPremiumCents;

    Policy(String number, String holder, long monthlyPremiumCents) {
        this.number = number;
        this.holder = holder;
        this.monthlyPremiumCents = monthlyPremiumCents;
    }

    Policy(String number, String holder) {
        this(number, holder, 2500);
    }

    long yearlyPremiumCents() {
        return monthlyPremiumCents * 12;
    }
}
