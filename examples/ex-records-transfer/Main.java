public class Main {

    public static void main(String[] args) {
        Transfer transfer = new Transfer("de89 3704 0044 0532 0130 00", "DE02120300000000202051", 15000);
        IO.println(transfer);
        IO.println(transfer.reversed());
        IO.println(transfer.equals(new Transfer("DE89370400440532013000", "DE02120300000000202051", 15000)));
    }
}
