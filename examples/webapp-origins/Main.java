// An origin is scheme + host + port. The browser compares origins before it lets JavaScript read a response.
import java.net.URI;

String origin(String url) {
    URI uri = URI.create(url);
    int port = uri.getPort() != -1 ? uri.getPort() : switch (uri.getScheme()) {
        case "https" -> 443;
        case "http" -> 80;
        default -> throw new IllegalArgumentException("unknown scheme " + uri.getScheme());
    };
    return uri.getScheme() + "://" + uri.getHost() + ":" + port;
}

// Simplified: "site" = scheme + last two labels of the host (real browsers use the Public Suffix List).
String site(String url) {
    URI uri = URI.create(url);
    String[] labels = uri.getHost().split("[.]");
    String registrable = labels.length < 2 ? uri.getHost() : labels[labels.length - 2] + "." + labels[labels.length - 1];
    return uri.getScheme() + "://" + registrable;
}

void main() {
    String page = "https://portal.example-bank.de/dashboard";
    IO.println("Page origin: " + origin(page));
    IO.println();

    List<String> targets = List.of(
            "https://portal.example-bank.de/api/accounts",      // same origin – path doesn't matter
            "https://portal.example-bank.de:443/api/accounts",  // explicit default port – still the same
            "http://portal.example-bank.de/api/accounts",       // other scheme
            "https://portal.example-bank.de:8443/api/accounts", // other port
            "https://api.example-bank.de/accounts",             // other host, but the same site
            "https://api.other-bank.de/accounts");              // other site

    for (String target : targets) {
        boolean sameOrigin = origin(page).equals(origin(target));
        boolean sameSite = site(page).equals(site(target));
        IO.println("%-50s same origin: %-5s same site: %s".formatted(target, sameOrigin, sameSite));
    }
}
