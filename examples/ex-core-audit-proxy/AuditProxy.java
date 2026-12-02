import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

final class AuditProxy {

    /**
     * Returns a proxy that implements {@code type}, delegates every call to {@code target}
     * and adds one entry per call to {@code log}:
     *   "balance(DE01) -> 500.00"                                    (method returned a value)
     *   "transfer(DE01, DE02, 100.00) -> ok"                         (void method)
     *   "transfer(DE02, DE01, 999.00) -> failed: Insufficient funds" (method threw)
     * Exceptions of the target must reach the caller unchanged (same type, same message).
     */
    static <T> T audited(Class<T> type, T target, List<String> log) {
        // TODO 1: write an InvocationHandler (a lambda is fine) that
        //         - calls the real method with method.invoke(target, args),
        //         - adds describe(method, args) + " -> " + result to the log,
        //           or " -> ok" if the method is void (method.getReturnType() == void.class),
        //         - on InvocationTargetException adds " -> failed: " + the message of e.getCause()
        //           and rethrows e.getCause() – not the wrapper.
        // TODO 2: create the proxy with
        //         Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler)
        //         and return it with type.cast(...).
        return target;
    }

    /** "transfer(DE01, DE02, 100.00)" – already done for you. */
    static String describe(Method method, Object[] args) {
        String arguments = args == null ? "" : Arrays.stream(args).map(String::valueOf).collect(Collectors.joining(", "));
        return method.getName() + "(" + arguments + ")";
    }
}
