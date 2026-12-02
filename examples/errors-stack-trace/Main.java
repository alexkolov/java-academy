public class Main {

    static int parseAge(String text) {
        return Integer.parseInt(text);           // throws NumberFormatException for "forty-two"
    }

    static long premiumFor(String ageText) {
        int age = parseAge(ageText);
        return age < 25 ? 4500 : 2000;
    }

    public static void main(String[] args) {
        String input = IO.readln("Age: ");
        IO.println("Premium: " + premiumFor(input) + " cents");
    }
}
