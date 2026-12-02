void main() {
    printTable(4);
    IO.println();
    printTriangle(3);
}

void printTable(int size) {
    for (int row = 1; row <= size; row++) {
        for (int col = 1; col <= size; col++) {
            if (col > 1) {
                IO.print(" ");
            }
            IO.print(row * col);
        }
        IO.println();
    }
}

void printTriangle(int height) {
    for (int row = 1; row <= height; row++) {
        for (int i = 1; i <= row; i++) {
            IO.print("*");
        }
        IO.println();
    }
}
