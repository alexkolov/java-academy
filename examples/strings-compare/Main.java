void main() {
    String expected = "DE";
    String typed = "de".toUpperCase();   // also "DE" – but a new String object

    IO.println("typed:         " + typed);
    IO.println("==             " + (typed == expected));        // false: different objects
    IO.println("equals         " + typed.equals(expected));     // true: same characters

    // Ignore case
    IO.println("equalsIgnoreCase: " + "Gold".equalsIgnoreCase("GOLD"));

    // Sort order: negative, zero or positive
    IO.println("\"Becker\".compareTo(\"Meier\") = " + "Becker".compareTo("Meier"));
    IO.println("\"Meier\".compareTo(\"Becker\") = " + "Meier".compareTo("Becker"));
    IO.println("\"Meier\".compareTo(\"Meier\")  = " + "Meier".compareTo("Meier"));

    // Empty or only spaces?
    String comment = "   ";
    IO.println("isEmpty: " + comment.isEmpty() + ", isBlank: " + comment.isBlank());
}
