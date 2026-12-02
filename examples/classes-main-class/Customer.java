// A second class in its own file: Customer.java holds the class Customer.
public class Customer {
    String name;
    int yearOfBirth;

    Customer(String name, int yearOfBirth) {
        this.name = name;
        this.yearOfBirth = yearOfBirth;
    }

    String greeting() {
        return "Dear " + name + " (born " + yearOfBirth + ")";
    }
}
