---
title: Array Algorithms
minutes: 8
summary: |-
  - **Linear search:** check each element; return its index or `-1` if not found. Compare strings with `equals`.
  - **Counting:** a counter plus an `if` inside the loop.
  - **Reversing:** swap elements from both ends towards the middle (in place), or fill a new array from the back.
  - `Arrays.toString(array)` turns an array into readable text like `[80, 250, 1200]`.
  - `Arrays.sort(array)` sorts ascending – it changes the array itself. Sort a copy (`array.clone()`) to keep the original.
quiz:
  - question: 'What does `IO.println(amounts)` print for an `int[] amounts`?'
    options: [All values separated by commas, 'Something cryptic like `[I@1b6d3586`', The length of the array, Nothing – it does not compile]
    answer: 1
    explanation: Arrays don't have a readable text form. Use `Arrays.toString(amounts)`.
  - question: 'After `int[] a = {3, 1, 2}; Arrays.sort(a);` – what is in `a`?'
    options: ['`[3, 1, 2]` – sort returns a new array', '`[1, 2, 3]`', '`[3, 2, 1]`', '`[1, 3, 2]`']
    answer: 1
    explanation: '`Arrays.sort` sorts the array in place and returns nothing (`void`).'
  - question: What should a linear search usually return when the value is not in the array?
    options: ['`0`', '`-1`', '`length`', '`null`']
    answer: 1
    explanation: '`0` is a valid index, so it can''t mean "not found". `-1` is the convention used by `indexOf` methods throughout the JDK.'
exercise:
  example: ex-lists-array-algorithms
  title: Search, count, reverse, sort
  task: |
    Implement four classic array algorithms:

    1. `indexOf(policies, number)` – the index of the first policy number equal to `number`, or `-1`.
    2. `countAbove(amounts, limit)` – how many amounts are strictly greater than `limit`.
    3. `reversed(values)` – a **new** array with the values in reverse order; the original stays unchanged.
    4. `sortedText(amounts)` – the amounts sorted ascending as text, e.g. `"[80, 250, 1200]"`. Sort a `clone()`, not the original.
  checks:
    index-of: '`indexOf` finds the position or returns `-1`'
    count-above: '`countAbove` counts amounts greater than the limit'
    reversed: '`reversed` returns a new, reversed array'
    sorted-text: '`sortedText` returns the sorted values and keeps the original order'
---

# Array Algorithms

A handful of patterns cover most of what you'll do with arrays: finding a value, counting matches, reversing and sorting. Each one is a loop plus a small idea. Once you know them, you'll recognize them everywhere – also later in lists and streams.

::tryit{lists-array-algorithms}

## Linear search

To find a value, look at each element until you hit it. Return the **index** – that tells the caller where it is – or `-1` if it isn't there:

```java
int indexOf(String[] values, String wanted) {
    for (int i = 0; i < values.length; i++) {
        if (values[i].equals(wanted)) {
            return i;              // found: stop right here
        }
    }
    return -1;                     // checked everything, not found
}
```

Two details matter:

- `return` inside the loop ends the method as soon as the value is found. No need to keep looking.
- Strings are compared with `equals`, never `==`. `==` checks whether two references point to the same object, and two equal strings are often different objects.

This is called *linear* search because the work grows with the length: a million elements may need a million comparisons. Sorted data can be searched much faster (`Arrays.binarySearch`), but for small arrays the simple loop is fine.

## Counting and other accumulators

Counting is the sum pattern with a condition:

```java
int count = 0;
for (int amount : amounts) {
    if (amount > limit) {
        count++;
    }
}
```

The same shape gives you the sum of all large claims, the smallest premium or the number of overdrawn accounts. Only the variable and the update change.

## Reversing

There are two ways to reverse, and the difference matters:

**In place** – swap the first and last element, then the second and second-to-last, and so on until the two indexes meet in the middle. It changes the original array:

```java
for (int left = 0, right = values.length - 1; left < right; left++, right--) {
    int temp = values[left];
    values[left] = values[right];
    values[right] = temp;
}
```

The swap needs a temporary variable – without `temp`, the first assignment would overwrite a value you still need.

**Into a new array** – create `new int[values.length]` and copy each element to its mirrored position `values.length - 1 - i`. The original stays untouched, which is usually the safer choice for a method.

## `Arrays.toString` and `Arrays.sort`

The class `java.util.Arrays` has ready-made helpers. You don't need to write your own sort algorithm – the JDK's is fast and well tested.

```java
int[] amounts = {250, 1200, 80};
IO.println(Arrays.toString(amounts));   // [250, 1200, 80]
Arrays.sort(amounts);
IO.println(Arrays.toString(amounts));   // [80, 250, 1200]
```

- Printing an array directly gives something cryptic like `[I@1b6d3586` (type code and memory hash). `Arrays.toString` gives you the content.
- `Arrays.sort` sorts numbers ascending and strings alphabetically. It works **in place** and returns nothing.
- To keep the original order, sort a copy: `int[] copy = amounts.clone();`.

> [!NOTE]
> String sorting compares character codes: uppercase letters come before lowercase ones, and umlauts like `Ä` land after `Z`. For customer names in German you'd use a `Collator` – see the internationalization chapter.

Other useful helpers: `Arrays.fill(array, value)`, `Arrays.equals(a, b)` (compare content – `==` would compare references) and `Arrays.copyOf(array, newLength)`.
