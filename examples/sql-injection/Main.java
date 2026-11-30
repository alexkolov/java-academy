// Why you must never build SQL by gluing strings together.
// (No database here – the program shows the SQL that would be sent.)

String findCustomerUnsafe(String name) {
    return "SELECT * FROM customer WHERE last_name = '" + name + "'";
}

void main() {
    String[] inputs = {
            "Lovelace",
            "x' OR '1'='1",                          // returns ALL customers
            "x'; DELETE FROM customer; --"           // deletes the table (if the driver allows several statements)
    };

    IO.println("String concatenation – the input becomes part of the SQL code:");
    for (String input : inputs) {
        IO.println("  " + findCustomerUnsafe(input));
    }

    IO.println();
    IO.println("PreparedStatement – SQL and values travel separately:");
    String sql = "SELECT * FROM customer WHERE last_name = ?";
    for (String input : inputs) {
        IO.println("  " + sql + "   with parameter 1 = \"" + input + "\"");
    }
    IO.println("The database treats each parameter as a plain value, never as SQL.");
}
