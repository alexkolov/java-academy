public class Main {

    public static void main(String[] args) {
        Policy car = new Policy("P-1001", "Ada Lovelace", 4250);
        Policy home = new Policy("P-1002", "Alan Turing");

        IO.println(car.number + " / " + car.holder + " / " + car.monthlyPremiumCents + " cents per month");
        IO.println(home.number + " / " + home.holder + " / " + home.monthlyPremiumCents + " cents per month");
        IO.println("Car, yearly: " + car.yearlyPremiumCents() + " cents");
    }
}
