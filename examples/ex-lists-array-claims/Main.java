void main() {
    int[] claims = {12, 8, 15, 9, 11, 14};
    IO.println("Total: " + total(claims));
    IO.println("Highest: " + highest(claims));
    IO.println("Last: " + last(claims));
}

// TODO: return the sum of all values (0 for an empty array)
int total(int[] claims) {
    return 0;
}

// TODO: return the highest value. You may assume the array is not empty.
//       Hint: start with claims[0], not with 0 – the values might all be negative.
int highest(int[] claims) {
    return 0;
}

// TODO: return the last value. You may assume the array is not empty.
int last(int[] claims) {
    return claims[claims.length];
}
