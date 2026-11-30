import java.math.BigDecimal;

public class Main {
    public static void main(String[] args) {
        var controller = new PolicyController();
        System.out.println(controller.create(new PolicyRequest("Ada", new BigDecimal("420.00"))));
        System.out.println(controller.create(new PolicyRequest(" ", new BigDecimal("420.00"))));
        System.out.println(controller.get("P-1"));
        System.out.println(controller.delete("P-1"));
        System.out.println(controller.get("P-1"));
    }
}
