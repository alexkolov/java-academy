/**
 * A tiny version of what Spring Data JPA does with repository method names:
 * findByLastNameAndCity  ->  SELECT c FROM Customer c WHERE c.lastName = ?1 AND c.city = ?2
 */
final class QueryDerivation {
    private QueryDerivation() {}

    static String toJpql(String entity, String methodName) {
        // TODO 1: the method name must start with "findBy" and have at least one property after it,
        //         otherwise throw an IllegalArgumentException
        // TODO 2: the alias is the entity's first letter in lower case: Customer -> c
        // TODO 3: split the rest at "And" / "Or" – but only where they start a new word,
        //         i.e. are followed by an upper-case letter ("OrderDate" is one property!)
        // TODO 4: each property starts with a lower-case letter: LastName -> lastName;
        //         number the parameters ?1, ?2, … and join the conditions with AND / OR
        return "";
    }
}
