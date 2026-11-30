// A simulation of a REST resource "/policies": HTTP methods, status codes and idempotency.
// No network – each line is one request and the response the server would send.

record Request(String method, String path, String body) {}

record Response(int status, String body) {}

final Map<String, String> policies = new LinkedHashMap<>();
int nextId = 1;

Response handle(Request request) {
    String path = request.path();
    return switch (request.method()) {
        case "GET" -> path.equals("/policies")
                ? new Response(200, policies.toString())
                : policies.containsKey(path) ? new Response(200, policies.get(path)) : new Response(404, "Not Found");
        case "POST" -> {
            String location = "/policies/" + nextId++;
            policies.put(location, request.body());
            yield new Response(201, "Location: " + location);           // a new resource every time
        }
        case "PUT" -> {
            boolean existed = policies.containsKey(path);
            policies.put(path, request.body());                          // same result however often you send it
            yield new Response(existed ? 200 : 201, request.body());
        }
        case "DELETE" -> policies.remove(path) != null ? new Response(204, "") : new Response(404, "Not Found");
        default -> new Response(405, "Method Not Allowed");
    };
}

void main() {
    List<Request> requests = List.of(
            new Request("POST", "/policies", "{holder: Ada}"),
            new Request("POST", "/policies", "{holder: Ada}"),        // POST twice: two policies!
            new Request("GET", "/policies/1", ""),
            new Request("PUT", "/policies/1", "{holder: Ada Lovelace}"),
            new Request("PUT", "/policies/1", "{holder: Ada Lovelace}"), // PUT twice: same state
            new Request("DELETE", "/policies/2", ""),
            new Request("DELETE", "/policies/2", ""),
            new Request("GET", "/policies", ""),
            new Request("PATCH", "/policies/1", "{}"));

    for (Request request : requests) {
        Response response = handle(request);
        IO.println("%-6s %-12s -> %d %s".formatted(request.method(), request.path(), response.status(), response.body()));
    }
}
