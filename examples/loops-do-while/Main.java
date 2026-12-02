void main() {
    int age;
    do {                                      // the body runs at least once
        age = Integer.parseInt(IO.readln("Age of the policyholder (18-120): "));
        if (age < 18 || age > 120) {
            IO.println("Please enter an age between 18 and 120.");
        }
    } while (age < 18 || age > 120);          // checked AFTER every round

    IO.println("Age accepted: " + age);
}
