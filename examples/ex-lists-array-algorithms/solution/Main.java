void main() {
    String[] policies = {"POL-3007", "POL-1001", "POL-2042"};
    int[] amounts = {250, 1200, 80, 4300, 640};

    IO.println("Index of POL-1001: " + indexOf(policies, "POL-1001"));
    IO.println("Above 500: " + countAbove(amounts, 500));
    IO.println("Reversed: " + Arrays.toString(reversed(amounts)));
    IO.println("Sorted: " + sortedText(amounts));
    IO.println("Original: " + Arrays.toString(amounts));
}

int indexOf(String[] policies, String number) {
    for (int i = 0; i < policies.length; i++) {
        if (policies[i].equals(number)) {
            return i;
        }
    }
    return -1;
}

int countAbove(int[] amounts, int limit) {
    int count = 0;
    for (int amount : amounts) {
        if (amount > limit) {
            count++;
        }
    }
    return count;
}

int[] reversed(int[] values) {
    int[] result = new int[values.length];
    for (int i = 0; i < values.length; i++) {
        result[values.length - 1 - i] = values[i];
    }
    return result;
}

String sortedText(int[] amounts) {
    int[] copy = amounts.clone();
    Arrays.sort(copy);
    return Arrays.toString(copy);
}
