// What a web server does with an HTTP request – as plain text, without any framework.
// Change the request below (method, path, Accept header) and run it again.
void main() {
    String request = """
            GET /policies/KFZ-1001 HTTP/1.1
            Host: insurance.example
            Accept: application/json

            """;

    // 1. The first line: method, path and protocol
    String[] lines = request.split("\n");
    String[] first = lines[0].split(" ");
    String method = first[0];
    String path = first[1];
    IO.println("Method: " + method + ", path: " + path);

    // 2. The headers: "Name: value" until the empty line
    for (int i = 1; i < lines.length && !lines[i].isBlank(); i++) {
        IO.println("Header  " + lines[i]);
    }

    // 3. The server picks a status code and writes a response
    String response;
    if (!method.equals("GET")) {
        response = "HTTP/1.1 405 Method Not Allowed\nAllow: GET\n\n";
    } else if (path.equals("/policies/KFZ-1001")) {
        response = """
                HTTP/1.1 200 OK
                Content-Type: application/json

                {"number": "KFZ-1001", "status": "ACTIVE", "premium": "480.00"}
                """;
    } else {
        response = "HTTP/1.1 404 Not Found\nContent-Type: text/plain\n\nNo such policy\n";
    }
    IO.println("--- response ---");
    IO.print(response);
}
