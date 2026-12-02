public class Main {

    public static void main(String[] args) {
        PolicyService service = new PolicyService();

        for (String number : new String[] {"P-1001", "P-9999", " "}) {
            try {
                IO.println(number + ": " + service.monthlyPremiumCents(number) + " cents");
            } catch (PolicyNotFoundException e) {
                IO.println("Not found: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                IO.println("Invalid request: " + e.getMessage());
            }
        }
    }
}
