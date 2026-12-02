---
title: Two-Dimensional Arrays
minutes: 6
summary: |-
  - A two-dimensional array is an **array of arrays**: `int[][] grid = new int[3][4];` has 3 rows with 4 columns each.
  - Access an element with two indexes, row first: `grid[row][col]`.
  - `grid.length` is the number of rows, `grid[row].length` the number of columns in that row.
  - Process it with **nested loops**: the outer loop walks the rows, the inner loop the columns.
  - For tables of business data, lists of records are usually a better fit – grids suit fixed, rectangular data.
quiz:
  - question: 'In `int[][] claims = new int[3][4];` – what is `claims.length`?'
    options: ['`3`', '`4`', '`12`', '`7`']
    answer: 0
    explanation: The outer array has 3 elements – the rows. Each row is an `int[]` of length 4.
  - question: 'Which expression reads row 2, column 1 (counting from 0)?'
    options: ['`claims[1][2]`', '`claims[2][1]`', '`claims[2, 1]`', '`claims(2)(1)`']
    answer: 1
---

# Two-Dimensional Arrays

Some data comes as a table: claims per region and quarter, interest rates per term and rating, seats in rows. For that, Java lets you put arrays inside an array.

## An array of arrays

```java
int[][] claims = {
    {12, 15, 9, 20},    // row 0: North
    {8, 11, 14, 10},    // row 1: South
    {5, 7, 6, 9}        // row 2: West
};
```

`int[][]` reads as "array of `int[]`". The outer array holds the **rows**; each row is an ordinary `int[]`. To get one value, you index twice – first the row, then the column:

```java
int southQ3 = claims[1][2];      // 14
int[] north = claims[0];         // the whole first row
```

The sizes follow from that: `claims.length` is the number of rows (3), `claims[0].length` the number of columns in row 0 (4).

To create an empty grid, give both sizes: `new int[3][4]` – three rows of four zeros.

## Nested iteration

To visit every cell, nest two loops. The outer loop picks a row, the inner loop walks through the columns of that row:

::tryit{lists-grid}

Row totals need the row in the outer loop; column totals need the column in the outer loop. The example does both. Note `for (int[] row : claims)` – the enhanced `for` works here too, and each element is a whole row.

> [!TIP]
> Name your loop variables `row` and `col` instead of `i` and `j`. Mixing up the two indexes is the most common mistake with grids, and good names make it visible.

## When to use grids

Rows don't have to be the same length – Java arrays of arrays can be "jagged". In practice, two-dimensional arrays are used for fixed, rectangular data: game boards, matrices, lookup tables.

For business data like "claims with date, type and amount", don't build a grid of strings. You'll model one claim as a **record** (chapter 10) and keep many of them in a **list** – next lesson.
