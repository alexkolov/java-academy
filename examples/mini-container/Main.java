// A toy "application server": it owns the main method, manages the lifecycle of
// the deployed components and calls your code when a request arrives.
// Real servers (Tomcat, WildFly, …) do the same with the Jakarta Servlet API.

interface Servlet {
    default void init() {}
    String service(String path);
    default void destroy() {}
}

/** Your application code: no main method, no networking – just request handling. */
class HelloServlet implements Servlet {
    private int requests;

    @Override
    public void init() {
        IO.println("  [hello] init – load configuration, open connections");
    }

    @Override
    public String service(String path) {
        requests++;
        return "Hello! You are visitor #" + requests;
    }

    @Override
    public void destroy() {
        IO.println("  [hello] destroy – served " + requests + " requests");
    }
}

class PriceServlet implements Servlet {
    @Override
    public String service(String path) {
        return path.endsWith("/coffee") ? "Coffee costs 2.50" : "Unknown product";
    }
}

/** The container: maps context paths to deployed components. */
class Container {
    private final Map<String, Servlet> deployed = new LinkedHashMap<>();

    void deploy(String contextPath, Servlet servlet) {
        IO.println("Deploying " + contextPath);
        servlet.init();
        deployed.put(contextPath, servlet);
    }

    void handle(String path) {
        String response = deployed.entrySet().stream()
                .filter(entry -> path.startsWith(entry.getKey()))
                .findFirst()
                .map(entry -> entry.getValue().service(path))
                .orElse("404 Not Found");
        IO.println("GET " + path + " -> " + response);
    }

    void shutdown() {
        IO.println("Shutting down");
        deployed.values().forEach(Servlet::destroy);
    }
}

void main() {
    var server = new Container();
    server.deploy("/hello", new HelloServlet());
    server.deploy("/shop", new PriceServlet());

    server.handle("/hello");
    server.handle("/shop/coffee");
    server.handle("/hello");
    server.handle("/admin");

    server.shutdown();
}
