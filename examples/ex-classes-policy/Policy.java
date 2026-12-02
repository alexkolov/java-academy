public class Policy {
    // TODO 4: once the constructors work, make number and holder final.
    String number;
    String holder;
    long monthlyPremiumCents;

    Policy(String number, String holder, long monthlyPremiumCents) {
        // TODO 1: these lines assign each parameter to itself – the fields stay empty.
        //         Use this.number, this.holder, ... to set the fields.
        number = number;
        holder = holder;
        monthlyPremiumCents = monthlyPremiumCents;
    }

    Policy(String number, String holder) {
        // TODO 2: call the other constructor with this(...) and a monthly premium of 2500 cents.
    }

    long yearlyPremiumCents() {
        // TODO 3: twelve monthly premiums.
        return 0;
    }
}
