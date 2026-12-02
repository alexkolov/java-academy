void main() {
    String[] policies = {"POL-3007", "POL-1001", "POL-2042", "POL-1500"};
    int[] amounts = {250, 1200, 80, 4300, 640};

    // Arrays.toString turns an array into readable text.
    IO.println("Arrays.toString: " + Arrays.toString(amounts));

    // Linear search: look at every element until you find it.
    IO.println("Index of POL-2042: " + indexOf(policies, "POL-2042"));
    IO.println("Index of POL-9999: " + indexOf(policies, "POL-9999"));

    // Counting with a condition.
    IO.println("Claims above 500: " + countAbove(amounts, 500));

    // Reverse in place: swap from both ends towards the middle.
    reverse(amounts);
    IO.println("Reversed: " + Arrays.toString(amounts));

    // Sorting: numbers ascending, strings alphabetically. Arrays.sort changes the array itself.
    Arrays.sort(amounts);
    Arrays.sort(policies);
    IO.println("Sorted: " + Arrays.toString(amounts));
    IO.println("Sorted: " + Arrays.toString(policies));
}

int indexOf(String[] values, String wanted) {
    for (int i = 0; i < values.length; i++) {
        if (values[i].equals(wanted)) {
            return i;
        }
    }
    return -1;                       // the usual "not found" value
}

int countAbove(int[] values, int limit) {
    int count = 0;
    for (int value : values) {
        if (value > limit) {
            count++;
        }
    }
    return count;
}

void reverse(int[] values) {
    for (int left = 0, right = values.length - 1; left < right; left++, right--) {
        int temp = values[left];
        values[left] = values[right];
        values[right] = temp;
    }
}
