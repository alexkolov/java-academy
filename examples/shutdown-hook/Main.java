// Containers and cloud platforms stop your app with a SIGTERM signal.
// A shutdown hook gets a last chance to finish work cleanly before the JVM exits.

void main() {
    Runtime.getRuntime().addShutdownHook(Thread.ofPlatform().unstarted(() -> {
        IO.println("Shutdown hook running (SIGTERM or end of main)");
        IO.println("- stop accepting new requests");
        IO.println("- finish running requests");
        IO.println("- close database connections");
        IO.println("Bye!");
    }));

    IO.println("App started, handling requests ...");
    for (int i = 1; i <= 3; i++) {
        IO.println("Handled request " + i);
    }
    // Here main ends and the JVM shuts down – just as it would on `docker stop`.
}
