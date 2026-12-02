---
title: for Loops
minutes: 8
summary: |-
  - `for (init; condition; update) { … }` bundles the three parts of a counting loop in one line: `for (int year = 1; year <= 5; year++)`.
  - The loop variable exists only inside the loop. Count up (`i++`), down (`i--`) or in steps (`i += 2`).
  - Use `for` when you know the number of rounds in advance, `while` when a condition decides.
  - **Nested loops:** the inner loop runs completely for every round of the outer loop – rows × columns, as in a table.
  - Watch the bounds: `i < n` runs n times starting at 0, `i <= n` runs n times starting at 1. Mixing them up is the classic **off-by-one** error.

  ```java
  for (int row = 1; row <= 3; row++) {
      for (int col = 1; col <= 3; col++) {
          IO.print(row * col + " ");
      }
      IO.println();
  }
  ```
quiz:
  - question: How many times does `for (int i = 0; i < 5; i++)` run its body?
    options: ['4', '5', '6', Endlessly]
    answer: 1
    explanation: '`i` takes the values 0, 1, 2, 3, 4. At `i = 5` the condition `5 < 5` is false.'
  - question: 'How many stars does this print? `for (int r = 0; r < 3; r++) { for (int c = 0; c < 4; c++) { IO.print("*"); } }`'
    options: ['7', '12', '3', '4']
    answer: 1
    explanation: The inner loop prints 4 stars, and it runs once for each of the 3 outer rounds – 3 × 4 = 12.
  - question: Which loop counts 10, 8, 6, 4, 2?
    options:
      - '`for (int i = 10; i > 0; i -= 2)`'
      - '`for (int i = 10; i < 0; i -= 2)`'
      - '`for (int i = 2; i <= 10; i += 2)`'
      - '`for (int i = 10; i > 0; i--)`'
    answer: 0
exercise:
  example: ex-loops-table
  title: Multiplication table and triangle
  task: |
    Complete the two methods in `Main.java`. Both need **two nested `for` loops**.

    1. `printTable(size)` prints a multiplication table with `size` rows and columns. Numbers in a row are separated by **one space**, with no space at the end. `printTable(3)` prints:

       ```text
       1 2 3
       2 4 6
       3 6 9
       ```

    2. `printTriangle(height)` prints a triangle of stars. `printTriangle(3)` prints:

       ```text
       *
       **
       ***
       ```

    Hint: `IO.print` prints without a line break, `IO.println()` ends the row.
  checks:
    table-3: '`printTable(3)` prints the 3 × 3 table'
    table-sizes: '`printTable` works for other sizes (1 and 5)'
    triangle: '`printTriangle` prints the right number of stars per row'
---

# for Loops

Many loops count: twelve months, five years, every number from 1 to 100. With `while` you'd write the counter in three places – declare it, check it, increase it. The `for` loop puts all three in one line, where nobody can overlook them.

## The counting loop

Here a balance of 1000 EUR earns 3 % interest per year:

::tryit{loops-for}

The header `for (int year = 1; year <= 5; year++)` has three parts, separated by semicolons:

1. **Init** – `int year = 1` runs once, before the first round.
2. **Condition** – `year <= 5` is checked before every round, as in `while`.
3. **Update** – `year++` runs after every round.

So it's the same as this `while` loop – just more compact and harder to get wrong:

```java
int year = 1;
while (year <= 5) {
    // body
    year++;
}
```

The loop variable `year` exists only inside the `for` loop. After the loop, it's gone – that keeps it from being misused later.

The update can be anything: `i--` counts down, `i += 2` counts in steps of two, as the second loop in the example shows.

> [!NOTE]
> The example rounds the balance for printing with `"%.2f".formatted(balance)`. The balance itself is a `double` – fine for a demo, but real banking code uses `BigDecimal` (Intermediate).

## for or while?

Both loops can do the same things. Choose the one that says what you mean:

- **`for`** when the number of rounds is known before the loop starts: "for each of the 12 months", "from 1 to n".
- **`while`** when a condition decides and you can't tell how many rounds it takes: "until the debt is paid", "until the user types `done`".

## Off by one

The most common loop bug has a name: the **off-by-one error** – the loop runs one round too many or too few.

| Header | Values of `i` | Rounds |
|---|---|---|
| `for (int i = 0; i < 5; i++)` | 0, 1, 2, 3, 4 | 5 |
| `for (int i = 1; i <= 5; i++)` | 1, 2, 3, 4, 5 | 5 |
| `for (int i = 1; i < 5; i++)` | 1, 2, 3, 4 | 4 |
| `for (int i = 0; i <= 5; i++)` | 0, 1, 2, 3, 4, 5 | 6 |

Java programmers usually count from 0 with `<`, because that's how arrays and lists work (next chapters). For human-facing numbers like years or months, starting at 1 with `<=` reads more naturally. Either is fine – just check the first and the last value.

## Nested loops

A loop body can contain another loop. The **inner loop runs completely for every single round of the outer loop**:

::tryit{loops-nested}

In the multiplication table, the outer loop picks the row. For each row, the inner loop walks through all columns and prints `row * col`. After the inner loop, `IO.println()` ends the line. With 4 rows and 4 columns, the inner body runs 4 × 4 = 16 times.

The triangle shows a nice trick: the inner loop's bound depends on the outer variable (`i < row`). Row 1 gets one star, row 2 two stars, and so on.

Nested loops are everywhere: rows and columns of a table, every month of every year of a loan, every pair of two lists. Keep an eye on the work, though – two nested loops over 10000 items each mean 100 million rounds.
