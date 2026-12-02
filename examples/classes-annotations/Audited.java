import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Our own annotation. RUNTIME: it stays in the class file and can be read while the program runs.
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)         // only allowed on methods
public @interface Audited {
    String value() default "";      // an attribute, e.g. @Audited("cancel policy")
}
