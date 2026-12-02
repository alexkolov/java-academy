public class Main {

    public static void main(String[] args) {
        Policy car = new Policy("P-1001", "Ada Lovelace", 4250);
        Policy home = new Policy("P-1002", "Alan Turing");      // uses the default premium

        IO.println(car.describe());
        IO.println(home.describe());

        car.monthlyPremiumCents = 3999;                          // changes only the car policy
        IO.println(car.describe());
        IO.println("Yearly: " + car.yearlyPremiumCents() + " cents");

        // car.number = "P-9999";   // remove the // – the compiler refuses: number is final
    }
}
