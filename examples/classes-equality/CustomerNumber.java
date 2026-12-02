import java.util.Objects;

public class CustomerNumber {
    private final String value;

    CustomerNumber(String value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return "K-" + value;
    }

    // Two customer numbers are equal when their values are equal.
    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof CustomerNumber that)) return false;
        return value.equals(that.value);
    }

    // Equal objects must have the same hash code – otherwise HashSet and HashMap can't find them.
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}
