import java.lang.reflect.Method;

public class Main {

    public static void main(String[] args) throws Exception {
        PolicyService service = new PolicyService();

        // A tiny "framework": call methods by name and write an audit line if they carry @Audited.
        for (String methodName : new String[] {"show", "cancel", "changeAddress"}) {
            Method method = PolicyService.class.getMethod(methodName, String.class);   // reflection
            Audited audited = method.getAnnotation(Audited.class);                     // null if absent
            if (audited != null) {
                String action = audited.value().isEmpty() ? method.getName() : audited.value();
                IO.println("AUDIT: user ada runs '" + action + "'");
            }
            method.invoke(service, "P-1001");
        }
    }
}
