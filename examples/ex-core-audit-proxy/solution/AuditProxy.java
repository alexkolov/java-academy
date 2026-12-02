import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

final class AuditProxy {

    static <T> T audited(Class<T> type, T target, List<String> log) {
        InvocationHandler handler = (proxy, method, args) -> {
            String call = describe(method, args);
            try {
                Object result = method.invoke(target, args);
                log.add(call + " -> " + (method.getReturnType() == void.class ? "ok" : result));
                return result;
            } catch (InvocationTargetException e) {
                log.add(call + " -> failed: " + e.getCause().getMessage());
                throw e.getCause();
            }
        };
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler));
    }

    /** "transfer(DE01, DE02, 100.00)" – already done for you. */
    static String describe(Method method, Object[] args) {
        String arguments = args == null ? "" : Arrays.stream(args).map(String::valueOf).collect(Collectors.joining(", "));
        return method.getName() + "(" + arguments + ")";
    }
}
