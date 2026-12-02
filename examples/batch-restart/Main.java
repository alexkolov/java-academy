// Restart from the last commit, simulated in plain Java.
// The reader saves its position in the step's ExecutionContext at every commit (like saveState=true).
// Set SAVE_STATE to false and run again: the restart starts from the top and books interest twice.

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

record Account(String iban, BigDecimal balance) {}

record InterestBooking(String iban, BigDecimal amount) {}

class Main {
    static final boolean SAVE_STATE = true;
    static final int COMMIT_INTERVAL = 3;
    static final BigDecimal MONTHLY_RATE = new BigDecimal("0.0025");   // 3 % p.a. / 12

    static final List<Account> ACCOUNTS = List.of(
            new Account("DE02100100100006820101", new BigDecimal("1200.00")),
            new Account("DE02100100100006820102", new BigDecimal("5400.00")),
            new Account("DE02100100100006820103", new BigDecimal("830.50")),
            new Account("DE02100100100006820104", new BigDecimal("15000.00")),
            new Account("DE02100100100006820105", new BigDecimal("77.20")),
            new Account("DE02100100100006820106", new BigDecimal("2500.00")),
            new Account("DE02100100100006820107", new BigDecimal("9100.00")),
            new Account("DE02100100100006820108", new BigDecimal("640.00")));

    // Survives between executions – in Spring Batch these are database tables.
    static final List<InterestBooking> bookingTable = new ArrayList<>();
    static final Map<String, Object> stepExecutionContext = new HashMap<>();

    /** Runs the step; crashAt is the index of the account at which the JVM "dies" (-1 = no crash). */
    static String execute(int crashAt) {
        int position = SAVE_STATE ? (int) stepExecutionContext.getOrDefault("reader.position", 0) : 0;
        IO.println("open reader at position " + position);

        while (position < ACCOUNTS.size()) {
            List<InterestBooking> chunk = new ArrayList<>();          // the open transaction
            int end = Math.min(position + COMMIT_INTERVAL, ACCOUNTS.size());
            for (int i = position; i < end; i++) {
                if (i == crashAt) {
                    IO.println("  ** database connection lost while processing item " + i
                            + " – the open chunk is rolled back (" + chunk.size() + " uncommitted) **");
                    return "FAILED";
                }
                Account account = ACCOUNTS.get(i);
                BigDecimal interest = account.balance().multiply(MONTHLY_RATE).setScale(2, RoundingMode.HALF_EVEN);
                chunk.add(new InterestBooking(account.iban(), interest));
            }
            bookingTable.addAll(chunk);                                // commit: data …
            position = end;
            stepExecutionContext.put("reader.position", position);     // … and state, in one transaction
            IO.println("  commit items up to " + position + " (" + chunk.size() + " bookings)");
        }
        return "COMPLETED";
    }

    public static void main(String[] args) {
        IO.println("JobExecution #1: " + execute(7) + "\n");
        IO.println("JobExecution #2 (restart): " + execute(-1) + "\n");

        long distinct = bookingTable.stream().map(InterestBooking::iban).distinct().count();
        IO.println("bookings in table: " + bookingTable.size() + ", accounts: " + ACCOUNTS.size()
                + (bookingTable.size() == distinct ? " – every account booked exactly once" : " – DUPLICATE bookings!"));
    }
}
