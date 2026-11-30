// Plays the role of Spring: wires the beans and sends a few "requests" to the controller.
void main() {
    var claims = new ClaimRepository();
    var controller = new ClaimController(new ClaimService(new PolicyRepository(), claims));

    send(controller, "HR-1001", LocalDate.of(2026, 3, 14), new BigDecimal("850.00"));
    send(controller, "HR-1001", LocalDate.of(2026, 7, 2), new BigDecimal("24000.00"));
    send(controller, "HR-1002", LocalDate.of(2025, 5, 1), new BigDecimal("300.00"));
    send(controller, "HR-1001", LocalDate.of(2027, 1, 5), new BigDecimal("300.00"));
    send(controller, "XX-0", LocalDate.of(2026, 1, 5), new BigDecimal("300.00"));

    IO.println("Stored claims: " + claims.findAll());
}

void send(ClaimController controller, String policy, LocalDate date, BigDecimal amount) {
    Map<String, Object> model = new HashMap<>();
    String view = controller.report(policy, date, amount, model);
    IO.println("POST /claims " + policy + " " + date + " " + amount + " -> " + view + " " + model);
}
