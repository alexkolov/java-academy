// How a reverse proxy (or Spring Boot itself) serves a single-page app and its REST API on one origin.
// No network – each line is one browser request and the rule that answers it.

record Answer(int status, String servedBy, String body) {}

final Set<String> staticFiles = Set.of("index.html", "main.3f2a9c.js", "styles.81bd04.css", "assets/logo.svg");

Answer route(String path) {
    if (path.startsWith("/api/")) {
        return api(path);                                        // 1. API calls go to Spring Boot – never to index.html
    }
    String file = path.equals("/") ? "index.html" : path.substring(1);
    if (staticFiles.contains(file)) {
        return new Answer(200, "static", file);                  // 2. files that exist are served as they are
    }
    if (file.contains(".")) {
        return new Answer(404, "static", "Not Found");           // 3. a missing file stays a 404
    }
    return new Answer(200, "fallback", "index.html");            // 4. every other path is a client-side route
}

Answer api(String path) {
    return switch (path) {
        case "/api/policies/P-1" -> new Answer(200, "spring", "{\"number\":\"P-1\",\"yearlyPremium\":\"412.50\"}");
        default -> new Answer(404, "spring", "{\"title\":\"Not Found\",\"status\":404}");   // a ProblemDetail
    };
}

void main() {
    List<String> requests = List.of(
            "/",                        // the user opens the portal
            "/main.3f2a9c.js",          // the browser loads the app bundle
            "/policies/P-1",            // deep link or browser refresh on an Angular route
            "/api/policies/P-1",        // the app fetches data
            "/api/policies/P-99",       // unknown resource: JSON 404, not the HTML of the app
            "/favicon.ico");            // missing file: 404, not index.html

    for (String path : requests) {
        Answer answer = route(path);
        IO.println("GET %-20s -> %d  %-8s %s".formatted(path, answer.status(), answer.servedBy(), answer.body()));
    }
}
