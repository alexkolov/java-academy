void main() {
    // A small multiplication table: the inner loop runs completely for every round of the outer loop.
    for (int row = 1; row <= 4; row++) {
        for (int col = 1; col <= 4; col++) {
            IO.print("%4d".formatted(row * col));
        }
        IO.println();   // end of the row
    }

    IO.println();

    // A pattern: row number = number of stars
    for (int row = 1; row <= 4; row++) {
        for (int i = 0; i < row; i++) {
            IO.print("*");
        }
        IO.println();
    }
}
