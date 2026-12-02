void main() {
    IO.println("4! = " + factorial(4, ""));
    IO.println();

    for (int n = 0; n <= 10; n++) {
        IO.print(fibonacci(n) + " ");
    }
    IO.println();
}

// The second parameter only makes the call stack visible: each level is indented a bit more.
long factorial(int n, String indent) {
    IO.println(indent + "factorial(" + n + ") called");
    if (n <= 1) {                                   // base case: stops the recursion
        IO.println(indent + "factorial(" + n + ") returns 1");
        return 1;
    }
    long result = n * factorial(n - 1, indent + "  ");   // recursive case: a smaller problem
    IO.println(indent + "factorial(" + n + ") returns " + result);
    return result;
}

int fibonacci(int n) {
    if (n < 2) {
        return n;                                   // fibonacci(0) = 0, fibonacci(1) = 1
    }
    return fibonacci(n - 1) + fibonacci(n - 2);
}
