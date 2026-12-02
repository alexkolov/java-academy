public record Transfer(String fromIban, String toIban, long amountCents) {

    // TODO 1: add a compact constructor (public Transfer { ... }) that
    //   - throws an IllegalArgumentException if fromIban or toIban is null or blank,
    //   - normalizes both IBANs: remove all spaces and convert to upper case,
    //   - throws an IllegalArgumentException if amountCents is zero or negative,
    //   - throws an IllegalArgumentException if (after normalizing) both IBANs are the same.

    // TODO 2: return a NEW transfer with the IBANs swapped and the same amount (a refund).
    public Transfer reversed() {
        return this;
    }
}
