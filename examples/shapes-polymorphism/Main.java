import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<Shape> shapes = List.of(new Circle(1), new Rectangle(2, 3), new Circle(0.5));

        double total = 0;
        for (Shape shape : shapes) {
            System.out.println(shape.describe()); // dynamic dispatch picks the right area()
            total += shape.area();
        }
        System.out.printf("Total area: %.2f%n", total);
    }
}
