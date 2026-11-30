final class Checks {
    static void define(CheckKit t) {
        t.check("single", () -> t.expectEquals(
                "SELECT p FROM Policy p WHERE p.policyNumber = ?1",
                QueryDerivation.toJpql("Policy", "findByPolicyNumber"),
                "toJpql(\"Policy\", \"findByPolicyNumber\")"));
        t.check("and-or", () -> {
            t.expectEquals(
                    "SELECT c FROM Customer c WHERE c.lastName = ?1 AND c.city = ?2",
                    QueryDerivation.toJpql("Customer", "findByLastNameAndCity"),
                    "toJpql(\"Customer\", \"findByLastNameAndCity\")");
            t.expectEquals(
                    "SELECT c FROM Customer c WHERE c.email = ?1 OR c.phone = ?2 AND c.active = ?3",
                    QueryDerivation.toJpql("Customer", "findByEmailOrPhoneAndActive"),
                    "toJpql(\"Customer\", \"findByEmailOrPhoneAndActive\")");
        });
        t.check("word-boundaries", () -> {
            t.expectEquals(
                    "SELECT o FROM Order o WHERE o.orderDate = ?1 OR o.brand = ?2",
                    QueryDerivation.toJpql("Order", "findByOrderDateOrBrand"),
                    "toJpql(\"Order\", \"findByOrderDateOrBrand\") – \"OrderDate\" and \"Brand\" contain \"Or\"/\"and\" but are single properties");
        });
        t.check("invalid", () -> {
            for (String bad : new String[] {"getByName", "findBy", "deleteAll"}) {
                String result;
                try {
                    result = QueryDerivation.toJpql("Customer", bad);
                } catch (IllegalArgumentException expected) {
                    continue;
                }
                t.fail("toJpql(\"Customer\", \"" + bad + "\") should throw an IllegalArgumentException but returned \"" + result + "\".");
            }
        });
    }
}
