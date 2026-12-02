void main() {
    int total = 0;
    int count = 0;

    String line = IO.readln("Amount (or done): ");
    while (!line.equals("done")) {           // "done" is the sentinel – it ends the input
        int amount = Integer.parseInt(line);
        total += amount;
        count++;
        line = IO.readln("Amount (or done): ");   // read the next value – or the loop never ends
    }
    IO.println();
    IO.println(count + " transactions, total " + total + " EUR");
}
