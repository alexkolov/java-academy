void main() {
    String holder = "Ada Lovelace";
    String policy = "  kfz-2026-0042  ";

    // Concatenation with +
    IO.println("Policy holder: " + holder);

    // Length and single characters (index starts at 0)
    IO.println("Length: " + holder.length());          // 12
    IO.println("First char: " + holder.charAt(0));      // A

    // Parts of a string
    int space = holder.indexOf(' ');                    // 3
    IO.println("First name: " + holder.substring(0, space));   // Ada
    IO.println("Last name: " + holder.substring(space + 1));   // Lovelace

    // Cleaning up and changing case
    String clean = policy.strip().toUpperCase();
    IO.println("[" + policy + "] -> [" + clean + "]");
    IO.println(clean.replace("-", "/"));

    // Strings are immutable: methods return a NEW string
    holder.toUpperCase();
    IO.println("Still: " + holder);
}
