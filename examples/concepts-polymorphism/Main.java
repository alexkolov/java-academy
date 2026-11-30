// An interface says WHAT a type can do – not how.
interface Policy {
    String name();

    BigDecimal yearlyPremium();
}

// Two classes implement the interface, each in its own way.
class CarPolicy implements Policy {
    private final int horsePower;

    CarPolicy(int horsePower) {
        this.horsePower = horsePower;
    }

    @Override
    public String name() {
        return "Car (" + horsePower + " hp)";
    }

    @Override
    public BigDecimal yearlyPremium() {
        return new BigDecimal("300.00").add(BigDecimal.valueOf(horsePower).multiply(new BigDecimal("1.50")));
    }
}

class HomePolicy implements Policy {
    private final BigDecimal insuredSum;

    HomePolicy(BigDecimal insuredSum) {
        this.insuredSum = insuredSum;
    }

    @Override
    public String name() {
        return "Home (" + insuredSum + " EUR)";
    }

    @Override
    public BigDecimal yearlyPremium() {
        return insuredSum.multiply(new BigDecimal("0.0012")).setScale(2, RoundingMode.HALF_UP);
    }
}

void main() {
    // The list only knows "Policy" – each object brings its own calculation.
    List<Policy> policies = List.of(new CarPolicy(120), new HomePolicy(new BigDecimal("250000")));

    BigDecimal total = BigDecimal.ZERO;
    for (Policy policy : policies) {
        IO.println(policy.name() + ": " + policy.yearlyPremium() + " EUR");
        total = total.add(policy.yearlyPremium());
    }
    IO.println("Total: " + total + " EUR");
}
