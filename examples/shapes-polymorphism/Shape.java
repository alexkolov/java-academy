/** Every shape can tell its area – how it does that is up to each implementation. */
public interface Shape {
    double area();

    default String describe() {
        return "%s with area %.2f".formatted(getClass().getSimpleName(), area());
    }
}
