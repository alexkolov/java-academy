public class Main {

    public static void main(String[] args) {
        Account account = new Account("DE89 3704 0044 0532 0130 00");
        account.deposit(10000);
        account.withdraw(2500);
        IO.println(account.getIban() + ": " + account.getBalanceCents() + " cents");

        // account.balanceCents = -1_000_000;   // remove the // – private fields can't be touched from outside
        // account.withdraw(50000);             // remove the // – the account refuses and the program stops
    }
}
