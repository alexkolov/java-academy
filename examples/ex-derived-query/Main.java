public class Main {
    public static void main(String[] args) {
        System.out.println(QueryDerivation.toJpql("Policy", "findByPolicyNumber"));
        System.out.println(QueryDerivation.toJpql("Customer", "findByLastNameAndCity"));
        System.out.println(QueryDerivation.toJpql("Order", "findByOrderDateOrStatus"));
    }
}
