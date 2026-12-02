void main() {
    // A primitive: the method gets a copy of the value.
    int premium = 500;
    raise(premium);
    IO.println("premium after raise: " + premium);       // still 500

    // Return the new value instead – the caller decides what to do with it.
    premium = raised(premium);
    IO.println("premium after raised: " + premium);      // 550

    // A reference: the method gets a copy of the reference – both point to the same array.
    int[] premiums = {500, 800};
    raiseAll(premiums);
    IO.println("first premium in the array: " + premiums[0]);   // 550 – changed!

    // Same with a StringBuilder: the method changes the one shared object.
    StringBuilder log = new StringBuilder("Policy created");
    addNote(log);
    IO.println(log);
}

void raise(int amount) {
    amount = amount + 50;          // changes only the local copy
}

int raised(int amount) {
    return amount + 50;
}

void raiseAll(int[] amounts) {
    amounts[0] = amounts[0] + 50;  // changes the object the reference points to
}

void addNote(StringBuilder text) {
    text.append(", premium raised");
}
