// How Spring adds behaviour around your beans: a JDK dynamic proxy implements the
// same interface, runs extra code ("advice") and then calls the real object.
// Watch the last call: renew() calls this.quote() – that call never reaches the proxy.

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.Arrays;

interface QuoteService {
    BigDecimal quote(String product, int age);
    BigDecimal renew(String policyNumber, int age);
}

class DefaultQuoteService implements QuoteService {
    @Override
    public BigDecimal quote(String product, int age) {
        if (age < 18) {
            throw new IllegalArgumentException("Too young for a policy: " + age);
        }
        BigDecimal base = product.equals("car") ? new BigDecimal("300.00") : new BigDecimal("120.00");
        return age < 25 ? base.add(new BigDecimal("150.00")) : base;
    }

    @Override
    public BigDecimal renew(String policyNumber, int age) {
        return quote("car", age);   // self-invocation: "this" is the real object, not the proxy
    }
}

/** The "aspect": audit every call that goes through the proxy. */
class AuditHandler implements InvocationHandler {
    private final Object target;

    AuditHandler(Object target) {
        this.target = target;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        String call = method.getName() + Arrays.toString(args == null ? new Object[0] : args);
        IO.println("  AUDIT before " + call);
        try {
            Object result = method.invoke(target, args);   // "proceed" to the real method
            IO.println("  AUDIT after  " + call + " = " + result);
            return result;
        } catch (InvocationTargetException e) {
            IO.println("  AUDIT failed " + call + ": " + e.getCause());
            throw e.getCause();                             // rethrow the original exception
        }
    }
}

class Main {
    public static void main(String[] args) {
        QuoteService target = new DefaultQuoteService();
        QuoteService service = (QuoteService) Proxy.newProxyInstance(
                QuoteService.class.getClassLoader(),
                new Class<?>[] {QuoteService.class},
                new AuditHandler(target));

        IO.println("Class of the injected object: " + service.getClass().getSimpleName());

        IO.println("quote via proxy:");
        IO.println("-> " + service.quote("car", 23));

        IO.println("renew via proxy (calls quote internally):");
        IO.println("-> " + service.renew("KFZ-1", 40));

        IO.println("quote that fails:");
        try {
            service.quote("car", 16);
        } catch (IllegalArgumentException e) {
            IO.println("-> caller sees the original " + e.getClass().getSimpleName());
        }
    }
}
