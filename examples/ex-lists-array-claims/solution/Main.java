void main() {
    int[] claims = {12, 8, 15, 9, 11, 14};
    IO.println("Total: " + total(claims));
    IO.println("Highest: " + highest(claims));
    IO.println("Last: " + last(claims));
}

int total(int[] claims) {
    int sum = 0;
    for (int count : claims) {
        sum += count;
    }
    return sum;
}

int highest(int[] claims) {
    int max = claims[0];
    for (int count : claims) {
        if (count > max) {
            max = count;
        }
    }
    return max;
}

int last(int[] claims) {
    return claims[claims.length - 1];
}
