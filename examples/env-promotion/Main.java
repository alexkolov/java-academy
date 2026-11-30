// A release moves through the environments. The artifact never changes – only the stage it runs in.
// Production additionally needs an approval from someone other than the author (four-eyes principle).

record Artifact(String name, String version, String digest, String author) {}

record Stage(String name, boolean needsApproval) {}

final List<Stage> stages = List.of(
        new Stage("test", false),
        new Stage("staging", false),
        new Stage("production", true));

final Map<String, Artifact> running = new LinkedHashMap<>();

void main() {
    Artifact release = new Artifact("claims-service", "2.4.0", "sha256:9f3c1a", "ada");

    promote(release, "test", null);
    promote(release, "staging", null);
    promote(release, "production", "ada");      // the author approves their own change – try "grace"
    promote(release, "production", "grace");

    // Someone rebuilds "the same version" for production – a different artifact:
    Artifact rebuilt = new Artifact("claims-service", "2.4.0", "sha256:77b0e4", "ada");
    promote(rebuilt, "production", "grace");

    IO.println();
    running.forEach((stage, artifact) ->
            IO.println(stage + " runs " + artifact.version() + " (" + artifact.digest() + ")"));
}

void promote(Artifact artifact, String target, String approver) {
    int index = stages.stream().map(Stage::name).toList().indexOf(target);
    if (index > 0) {                             // every stage after "test" needs the same artifact before it
        Artifact previous = running.get(stages.get(index - 1).name());
        if (previous == null || !previous.digest().equals(artifact.digest())) {
            IO.println("✗ " + target + ": " + artifact.digest() + " was never tested in " + stages.get(index - 1).name());
            return;
        }
    }
    Stage stage = stages.get(index);
    if (stage.needsApproval() && (approver == null || approver.equals(artifact.author()))) {
        IO.println("✗ " + target + ": needs approval by a second person (approver: " + approver + ")");
        return;
    }
    running.put(target, artifact);
    IO.println("✓ " + target + ": deployed " + artifact.version() + (approver != null ? ", approved by " + approver : ""));
}
