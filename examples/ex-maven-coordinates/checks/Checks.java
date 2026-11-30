final class Checks {
    static void define(CheckKit t) {
        t.check("group-path", () -> {
            Object path = t.call("repositoryPath", "org.junit.jupiter:junit-jupiter:6.0.0");
            t.expect(path instanceof String s && s.startsWith("org/junit/jupiter/"),
                    "The path should start with the groupId, dots replaced by slashes: \"org/junit/jupiter/…\" – got \"" + path + "\".");
        });
        t.check("full-path", () -> {
            t.expectEquals("org/junit/jupiter/junit-jupiter/6.0.0/junit-jupiter-6.0.0.jar",
                    t.call("repositoryPath", "org.junit.jupiter:junit-jupiter:6.0.0"),
                    "repositoryPath(\"org.junit.jupiter:junit-jupiter:6.0.0\")");
            t.expectEquals("com/google/guava/guava/33.4.0-jre/guava-33.4.0-jre.jar",
                    t.call("repositoryPath", "com.google.guava:guava:33.4.0-jre"),
                    "repositoryPath(\"com.google.guava:guava:33.4.0-jre\")");
            t.expectEquals("junit/junit/4.13.2/junit-4.13.2.jar",
                    t.call("repositoryPath", "junit:junit:4.13.2"),
                    "repositoryPath(\"junit:junit:4.13.2\")");
        });
        t.check("invalid", () -> {
            for (String bad : new String[] {"junit-4.13.2", "junit:junit", "a:b:c:d"}) {
                try {
                    Object result = t.call("repositoryPath", bad);
                    t.fail("repositoryPath(\"" + bad + "\") should throw an IllegalArgumentException but returned \"" + result + "\".");
                } catch (IllegalArgumentException expected) {
                    // correct
                } catch (CheckKit.CheckFailed failed) {
                    throw failed;
                } catch (Throwable other) {
                    t.fail("repositoryPath(\"" + bad + "\") should throw an IllegalArgumentException, not " + other.getClass().getSimpleName() + ".");
                }
            }
        });
    }
}
