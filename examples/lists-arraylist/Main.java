void main() {
    // A list OF strings: List is the type you program against, ArrayList the implementation.
    List<String> policies = new ArrayList<>();
    policies.add("POL-1001");
    policies.add("POL-1002");
    policies.add("POL-1003");

    IO.println(policies);                                  // lists print nicely on their own
    IO.println("Size: " + policies.size());
    IO.println("First: " + policies.get(0));
    IO.println("Contains POL-1002? " + policies.contains("POL-1002"));

    policies.remove("POL-1002");                           // remove by value
    policies.add(0, "POL-0999");                           // insert at index 0
    IO.println("After changes: " + policies);

    for (String number : policies) {
        IO.println("- " + number);
    }

    // Lists hold objects, so numbers go in as Integer – Java converts automatically (autoboxing).
    List<Integer> amounts = new ArrayList<>();
    amounts.add(250);                                      // int 250 -> Integer
    amounts.add(1200);
    int first = amounts.get(0);                            // Integer -> int (unboxing)
    IO.println("First amount + 50 = " + (first + 50));

    // List.of: a fixed list – you can read it, but not change it.
    List<String> types = List.of("car", "home", "liability");
    IO.println(types + " has " + types.size() + " entries");
    // Try it: types.add("travel"); throws UnsupportedOperationException.
}
