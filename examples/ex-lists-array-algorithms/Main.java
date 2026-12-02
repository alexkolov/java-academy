void main() {
    String[] policies = {"POL-3007", "POL-1001", "POL-2042"};
    int[] amounts = {250, 1200, 80, 4300, 640};

    IO.println("Index of POL-1001: " + indexOf(policies, "POL-1001"));
    IO.println("Above 500: " + countAbove(amounts, 500));
    IO.println("Reversed: " + Arrays.toString(reversed(amounts)));
    IO.println("Sorted: " + sortedText(amounts));
    IO.println("Original: " + Arrays.toString(amounts));
}

// TODO: return the index of the first element that equals number, or -1 if there is none.
//       Compare strings with equals, not ==.
int indexOf(String[] policies, String number) {
    return -1;
}

// TODO: count the amounts that are strictly greater than limit
int countAbove(int[] amounts, int limit) {
    return 0;
}

// TODO: return a NEW array with the values in reverse order. Don't change the original.
//       Hint: new int[values.length], then copy values[i] to position values.length - 1 - i.
int[] reversed(int[] values) {
    return values;
}

// TODO: return the amounts sorted ascending as text, e.g. "[80, 250, 640]".
//       Sort a copy (amounts.clone()) with Arrays.sort so the original stays unchanged,
//       then use Arrays.toString.
String sortedText(int[] amounts) {
    return "";
}
