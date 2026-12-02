import java.util.Objects;

public class Iban {
    private final String value;    // without spaces, upper case, e.g. "DE89370400440532013000"

    Iban(String text) {
        this.value = text.replace(" ", "").toUpperCase();
    }

    @Override
    public String toString() {
        return grouped();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Iban that)) return false;
        return value.equals(that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    /** The value in groups of four characters, separated by spaces. */
    private String grouped() {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            if (i > 0 && i % 4 == 0) {
                result.append(' ');
            }
            result.append(value.charAt(i));
        }
        return result.toString();
    }
}
