// A simulation of Maven's default lifecycle: asking for one phase runs every phase before it.
record Step(String phase, String goal) {}

final List<Step> lifecycle = List.of(
        new Step("validate", "–"),
        new Step("compile", "compiler:compile"),
        new Step("test", "surefire:test"),
        new Step("package", "jar:jar"),
        new Step("verify", "–"),
        new Step("install", "install:install"),
        new Step("deploy", "deploy:deploy"));

void main() {
    // Try "test", "install" or a typo like "packge".
    mvn("package");
}

void mvn(String target) {
    int last = -1;
    for (int i = 0; i < lifecycle.size(); i++) {
        if (lifecycle.get(i).phase().equals(target)) {
            last = i;
        }
    }
    IO.println("$ mvn " + target);
    if (last < 0) {
        IO.println("[ERROR] Unknown lifecycle phase \"" + target + "\"");
        return;
    }
    for (int i = 0; i <= last; i++) {
        Step step = lifecycle.get(i);
        IO.println("[INFO] %-9s -> %s".formatted(step.phase(), step.goal()));
    }
    IO.println("[INFO] BUILD SUCCESS");
}
