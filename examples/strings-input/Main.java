void main() {
    String name = IO.readln("Your name: ");
    int age = Integer.parseInt(IO.readln("Your age: "));
    double income = Double.parseDouble(IO.readln("Monthly income: "));

    IO.println();
    IO.println("Hello, " + name + "!");
    IO.println("In 10 years you will be " + (age + 10) + ".");
    IO.println("Yearly income: " + income * 12);

    // Try it: change the input to "thirty-four" for the age and press Run.
}
