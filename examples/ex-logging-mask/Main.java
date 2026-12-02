class Main {
    public static void main(String[] args) {
        String[] messages = {
                "Transfer of 250.00 EUR from DE89 3704 0044 0532 0130 00 to DE02120300000000202051 approved",
                "Payment with card 4111-1111-1111-1111 for policy KFZ-1001 declined",
                "Claim CLM-4711 for 1250.00 EUR approved by clerk42",
        };
        for (String message : messages) {
            IO.println(LogMasker.mask(message));
        }
    }
}
