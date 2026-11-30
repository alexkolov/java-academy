import java.util.LinkedHashMap;
import java.util.Map;

/** A tiny version of Spring's Model: named values that the controller hands to the view. */
class Model {
    private final Map<String, Object> attributes = new LinkedHashMap<>();

    Model addAttribute(String name, Object value) {
        attributes.put(name, value);
        return this;
    }

    Object getAttribute(String name) {
        return attributes.get(name);
    }

    @Override
    public String toString() {
        return attributes.toString();
    }
}
