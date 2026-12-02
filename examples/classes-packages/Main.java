import de.example.insurance.Policy;
import de.example.insurance.PremiumRules;

import java.util.ArrayList;     // classes outside java.lang need an import
import java.util.List;

public class Main {

    public static void main(String[] args) {
        List<Policy> policies = new ArrayList<>();
        policies.add(new Policy(4250));
        policies.add(new Policy(300));      // below the minimum

        for (Policy policy : policies) {
            IO.println(policy.number() + ": " + policy.premiumCents() + " cents, with tax "
                    + PremiumRules.withTax(policy.premiumCents()));
        }
        IO.println("Policies created: " + Policy.created());   // static: called on the class
        IO.println("Biggest int: " + Integer.MAX_VALUE);       // java.lang – no import needed
    }
}
