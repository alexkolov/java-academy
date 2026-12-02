void main() {
    int n = Integer.parseInt(IO.readln("How many claims? "));

    int sum = 0;
    int min = Integer.MAX_VALUE;   // every real value is smaller
    int max = Integer.MIN_VALUE;   // every real value is larger

    for (int i = 1; i <= n; i++) {
        int amount = Integer.parseInt(IO.readln("Claim " + i + ": "));
        sum += amount;
        if (amount < min) {
            min = amount;
        }
        if (amount > max) {
            max = amount;
        }
    }

    IO.println();
    IO.println("Sum:     " + sum);
    IO.println("Average: " + (double) sum / n);   // cast, or integer division cuts the decimals
    IO.println("Min:     " + min);
    IO.println("Max:     " + max);
}
