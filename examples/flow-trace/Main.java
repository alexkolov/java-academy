void main() {
    int balance = 3000;
    int overdraft = 1000;
    int amount = Integer.parseInt(IO.readln("Withdraw EUR: "));

    IO.println("DEBUG balance=" + balance + " amount=" + amount);   // print debugging

    if (amount > balance + overdraft) {
        IO.println("Declined: limit exceeded.");
    } else if (amount > balance) {
        balance = balance - amount;
        IO.println("Approved, account is overdrawn: " + balance);
    } else {
        balance = balance - amount;
        IO.println("Approved, new balance: " + balance);
    }
}
