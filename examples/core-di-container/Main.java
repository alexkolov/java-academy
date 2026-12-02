// A tiny dependency injection container in plain Java – roughly what Spring's
// application context does at startup: find @Component classes, call their
// constructors with matching beans (by type) and keep one instance of each.

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.reflect.Constructor;
import java.lang.reflect.Parameter;
import java.lang.reflect.ParameterizedType;
import java.math.BigDecimal;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Retention(RetentionPolicy.RUNTIME)
@interface Component {}

@Retention(RetentionPolicy.RUNTIME)
@interface Primary {}

// ---------- the application: no "new", only constructors ----------

interface PremiumRule {
    BigDecimal apply(int age, BigDecimal premium);
}

@Component
class YoungDriverSurcharge implements PremiumRule {
    public BigDecimal apply(int age, BigDecimal premium) {
        return age < 25 ? premium.add(new BigDecimal("150.00")) : premium;
    }
}

@Component
class LoyaltyDiscount implements PremiumRule {
    public BigDecimal apply(int age, BigDecimal premium) {
        return premium.subtract(new BigDecimal("20.00"));
    }
}

interface Notifier {
    void send(String holder, String text);
}

@Component
@Primary   // try: remove this line and run again
class EmailNotifier implements Notifier {
    public void send(String holder, String text) {
        IO.println("  email to " + holder + ": " + text);
    }
}

@Component
class LetterNotifier implements Notifier {
    public void send(String holder, String text) {
        IO.println("  letter to " + holder + ": " + text);
    }
}

@Component
class PremiumCalculator {
    private final List<PremiumRule> rules;

    PremiumCalculator(List<PremiumRule> rules) {   // all PremiumRule beans
        this.rules = rules;
    }

    BigDecimal premium(int age) {
        BigDecimal premium = new BigDecimal("400.00");
        for (PremiumRule rule : rules) {
            premium = rule.apply(age, premium);
        }
        return premium;
    }
}

@Component
class PolicyService {
    private final PremiumCalculator calculator;
    private final Notifier notifier;

    PolicyService(PremiumCalculator calculator, Notifier notifier) {
        this.calculator = calculator;
        this.notifier = notifier;
    }

    void issue(String holder, int age) {
        notifier.send(holder, "your premium is " + calculator.premium(age) + " EUR");
    }
}

// ---------- the container ----------

class MiniContext {
    private final List<Class<?>> components;
    private final Map<Class<?>, Object> singletons = new HashMap<>();
    private final Deque<Class<?>> inCreation = new ArrayDeque<>();

    MiniContext(Class<?>... scanned) {
        // Spring scans packages; here we get the classes handed in and keep the @Component ones.
        components = Arrays.stream(scanned).filter(c -> c.isAnnotationPresent(Component.class)).toList();
        components.forEach(this::instance);   // singletons are created eagerly at startup
    }

    <T> T getBean(Class<T> type) {
        List<Class<?>> matches = components.stream().filter(type::isAssignableFrom).toList();
        if (matches.isEmpty()) {
            throw new IllegalStateException("No bean of type " + type.getSimpleName());
        }
        if (matches.size() > 1) {
            List<Class<?>> primary = matches.stream().filter(c -> c.isAnnotationPresent(Primary.class)).toList();
            if (primary.size() != 1) {
                throw new IllegalStateException("Expected a single bean of type " + type.getSimpleName()
                        + " but found " + matches.size() + ": " + matches.stream().map(Class::getSimpleName).toList());
            }
            matches = primary;
        }
        return type.cast(instance(matches.getFirst()));
    }

    <T> List<T> getBeans(Class<T> type) {
        return components.stream().filter(type::isAssignableFrom).map(c -> type.cast(instance(c))).toList();
    }

    private Object instance(Class<?> type) {
        Object existing = singletons.get(type);
        if (existing != null) {
            return existing;
        }
        if (inCreation.contains(type)) {
            throw new IllegalStateException("Circular dependency involving " + type.getSimpleName());
        }
        inCreation.push(type);
        try {
            Constructor<?> constructor = type.getDeclaredConstructors()[0];   // one constructor → use it
            Object[] args = Arrays.stream(constructor.getParameters()).map(this::resolve).toArray();
            Object bean = constructor.newInstance(args);
            IO.println("created " + type.getSimpleName());
            singletons.put(type, bean);
            return bean;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot create " + type.getSimpleName(), e);
        } finally {
            inCreation.pop();
        }
    }

    private Object resolve(Parameter parameter) {
        if (parameter.getType() == List.class) {
            var elementType = ((ParameterizedType) parameter.getParameterizedType()).getActualTypeArguments()[0];
            return getBeans((Class<?>) elementType);
        }
        return getBean(parameter.getType());
    }
}

class Main {
    public static void main(String[] args) {
        IO.println("--- startup ---");
        var context = new MiniContext(PolicyService.class, PremiumCalculator.class, YoungDriverSurcharge.class,
                LoyaltyDiscount.class, EmailNotifier.class, LetterNotifier.class, String.class);

        IO.println("--- running ---");
        PolicyService service = context.getBean(PolicyService.class);
        service.issue("Ada", 23);
        service.issue("Ben", 41);

        IO.println("same instance: " + (service == context.getBean(PolicyService.class)));
    }
}
