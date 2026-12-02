public class Iban {
    private final String value;    // without spaces, upper case, e.g. "DE89370400440532013000"

    Iban(String text) {
        this.value = text.replace(" ", "").toUpperCase();
    }

    // TODO 1: override toString() so it returns grouped(), e.g. "DE89 3704 0044 0532 0130 00".

    // TODO 2: override equals(Object other): two Iban objects are equal when their values are equal.
    //         Return false for null and for objects that are not an Iban.

    // TODO 3: override hashCode() so that equal Iban objects have the same hash code.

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
