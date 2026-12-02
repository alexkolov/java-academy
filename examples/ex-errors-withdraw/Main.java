public class Main {

    public static void main(String[] args) {
        Account account = new Account("DE89370400440532013000", 5000);
        long[] requests = {2000, 8000, -100, 3000};

        for (long amount : requests) {
            try {
                account.withdraw(amount);
                IO.println("Withdrew " + amount + " cents, balance " + account.balanceCents());
            } catch (RuntimeException e) {
                IO.println("Refused (" + e.getClass().getSimpleName() + "): " + e.getMessage());
            }
        }
    }
}
