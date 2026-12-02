void main() {
    // Claims per region (rows) and quarter (columns).
    String[] regions = {"North", "South", "West"};
    int[][] claims = {
        {12, 15, 9, 20},
        {8, 11, 14, 10},
        {5, 7, 6, 9}
    };

    IO.println("South, Q3: " + claims[1][2]);
    IO.println("Rows: " + claims.length + ", columns: " + claims[0].length);

    // Nested loops: the outer loop walks the rows, the inner loop the columns of one row.
    for (int row = 0; row < claims.length; row++) {
        int sum = 0;
        for (int col = 0; col < claims[row].length; col++) {
            sum += claims[row][col];
        }
        IO.println(regions[row] + ": " + Arrays.toString(claims[row]) + " total " + sum);
    }

    // Column totals: now the column is the outer loop.
    for (int col = 0; col < claims[0].length; col++) {
        int sum = 0;
        for (int[] row : claims) {
            sum += row[col];
        }
        IO.println("Q" + (col + 1) + " total: " + sum);
    }
}
