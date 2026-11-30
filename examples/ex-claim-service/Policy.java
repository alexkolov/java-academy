import java.time.LocalDate;

/** Domain: an insurance policy with its coverage period. In Spring this would be a JPA @Entity. */
record Policy(String number, boolean active, LocalDate coverageStart, LocalDate coverageEnd) {}
