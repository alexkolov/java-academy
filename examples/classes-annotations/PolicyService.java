public class PolicyService {

    @Audited("cancel policy")
    public void cancel(String number) {
        IO.println("  Policy " + number + " cancelled.");
    }

    @Audited
    public void changeAddress(String number) {
        IO.println("  Address of " + number + " changed.");
    }

    public void show(String number) {          // no annotation – nothing is audited
        IO.println("  Showing " + number + ".");
    }
}
