---
title: break, continue and Loop Design
minutes: 7
summary: |-
  - `break` leaves the loop immediately; the program continues after the loop. Use it when the answer is found ("first year above 1500 EUR").
  - `continue` skips the rest of the current round and starts the next one. Use it to skip entries you don't want to process.
  - In nested loops, `break` and `continue` affect only the **innermost** loop.
  - **Accumulator:** a variable that collects a result, e.g. `total += amount`. **Counter:** counts how often something happened, e.g. `count++`. Initialize both **before** the loop.
  - Choose the loop by the question: known number of rounds → `for`, condition decides → `while`, at least once → `do-while`.

  ```java
  for (int month = 1; month <= 12; month++) {
      if (month == 7 || month == 8) {
          continue;          // payment holiday
      }
      paid += rate;
  }
  ```
quiz:
  - question: What does `continue` do inside a `for` loop?
    options:
      - Ends the loop
      - Skips the rest of the body and goes on with the next round (after the update)
      - Restarts the loop from the beginning
      - Ends the program
    answer: 1
  - question: Where must `int total = 0;` go when it sums up amounts in a loop?
    options: [Inside the loop body, Before the loop, After the loop, In the loop condition]
    answer: 1
    explanation: Inside the body it would be reset to `0` in every round, and after the loop the sum would be lost.
  - question: 'What does this print? `for (int i = 1; i <= 5; i++) { if (i == 3) { break; } IO.print(i); }`'
    options: ['`12`', '`1245`', '`123`', '`12345`']
    answer: 0
---

# break, continue and Loop Design

So far, every loop ran until its condition became false. Sometimes you know earlier that you're done – or that the current round isn't worth processing. That's what `break` and `continue` are for. This lesson also looks at the building blocks inside most loops: accumulators and counters.

## break and continue

::tryit{loops-break-continue}

**`continue`** – the customer pays 250 EUR per month, but has a payment holiday in July and August. When `month` is 7 or 8, `continue` skips the rest of the body (`paid += rate`) and jumps straight to the next round. In a `for` loop, the update `month++` still runs.

**`break`** – how many years until 1000 EUR at 5 % reach 1500 EUR? `while (true)` would run forever, but `break` leaves the loop as soon as the answer is known. The program continues right after the loop.

`while (true)` with `break` is useful when the exit check sits naturally in the middle of the body. When the check is at the start anyway, a normal condition is clearer:

```java
while (balance < 1500) {
    year++;
    balance = balance * 1.05;
}
```

Use `break` and `continue` sparingly. One early exit makes a loop easier to read; four exits scattered through a long body make it a puzzle. In nested loops, both affect only the **innermost** loop they're in.

## Accumulators and counters

Most loops compute something. Two patterns cover the majority of cases:

- An **accumulator** collects a result over all rounds: a sum, a product, a text built step by step.
- A **counter** counts how often something happened: valid entries, rejected claims, overdrawn accounts.

```java
int total = 0;          // accumulator – starts at the neutral value for +
int rejected = 0;       // counter – starts at 0
for (int i = 1; i <= 4; i++) {
    int amount = Integer.parseInt(IO.readln("Claim " + i + ": "));
    if (amount > 10000) {
        rejected++;
        continue;
    }
    total += amount;
}
IO.println("Accepted total: " + total + ", rejected: " + rejected);
```

Three rules make these work:

1. **Declare and initialize before the loop.** Inside the body, the variable would be reset in every round.
2. **Start with the neutral value:** `0` for sums and counts, `1` for products, `""` for text.
3. **Use the result after the loop**, when all rounds are done.

## Designing a loop

When you write a loop, answer four questions – before typing any code:

| Question | Example: years until a savings target |
|---|---|
| What changes in each round? | The balance grows by the interest, the year count increases. |
| When does the loop stop? | When the balance reaches the target. |
| What do I need before the loop? | Start balance, `years = 0`; a check that the target is reachable at all. |
| What is the result after the loop? | The value of `years`. |

Then pick the loop that fits the answer to "when does it stop?":

- **A known number of rounds** (12 months, n claims) → `for`.
- **A condition you check before each round** (until the target is reached) → `while`.
- **A body that must run at least once** (ask until the input is valid) → `do-while`.

Finally, test the edges: what happens with zero rounds, with exactly one, and at the exact boundary value? That's where most loop bugs live – and where the debugger from the [IDE chapter](basics/ides/intellij-idea#the-debugger) helps: set a breakpoint inside the loop and watch the variables change round by round.
