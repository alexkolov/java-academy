// Why a Backend for Frontend helps: the same dashboard, loaded by the browser from general-purpose APIs
// versus from one BFF endpoint. The latencies are a model (no real network) – change them and compare.

record Request(String path, int bytes) {}

// Requests in the same round run in parallel; a round can only start when the previous one has answered.
record Round(List<Request> requests) {}

final int mobileRoundTripMs = 120;     // phone on a mobile network → data center
final int internalRoundTripMs = 4;     // BFF → service inside the data center

List<Round> dashboardRounds() {
    return List.of(
            new Round(List.of(new Request("GET /customers/42", 3_100))),
            new Round(List.of(
                    new Request("GET /customers/42/accounts", 9_800),
                    new Request("GET /customers/42/policies", 24_500),        // full policy documents
                    new Request("GET /customers/42/claims?status=OPEN", 7_200))),
            new Round(List.of(
                    new Request("GET /accounts/DE89...3000/balance", 600),
                    new Request("GET /accounts/DE12...4711/balance", 600),
                    new Request("GET /accounts/DE44...0815/balance", 600))));
}

void report(String title, int roundTrips, int roundTripMs, int requests, int bytes) {
    IO.println("%-34s %d requests, %d sequential round trips, ~%d ms, %,d bytes over the mobile network"
            .formatted(title, requests, roundTrips, roundTrips * roundTripMs, bytes));
}

void main() {
    List<Round> rounds = dashboardRounds();
    int requests = rounds.stream().mapToInt(r -> r.requests().size()).sum();
    int bytes = rounds.stream().flatMap(r -> r.requests().stream()).mapToInt(Request::bytes).sum();

    // Without BFF: every round crosses the mobile network, and every byte of the full representations too.
    report("Browser → general-purpose APIs:", rounds.size(), mobileRoundTripMs, requests, bytes);

    // With BFF: one round trip from the phone; the same rounds happen inside the data center.
    int dashboardViewBytes = 1_400;                                    // only the fields the screen shows
    int bffMs = mobileRoundTripMs + rounds.size() * internalRoundTripMs;
    IO.println("%-34s 1 request, 1 round trip from the phone, ~%d ms, %,d bytes over the mobile network"
            .formatted("Browser → BFF → APIs:", bffMs, dashboardViewBytes));
}
