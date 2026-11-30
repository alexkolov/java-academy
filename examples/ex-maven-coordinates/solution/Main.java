void main() {
    IO.println(repositoryPath("org.junit.jupiter:junit-jupiter:6.0.0"));
    IO.println(repositoryPath("junit:junit:4.13.2"));
}

// Turns "groupId:artifactId:version" into the path of the JAR inside a Maven repository.
String repositoryPath(String coordinates) {
    String[] parts = coordinates.split(":");
    if (parts.length != 3) {
        throw new IllegalArgumentException("Expected groupId:artifactId:version");
    }
    String groupPath = parts[0].replace('.', '/');
    String artifactId = parts[1];
    String version = parts[2];
    return groupPath + "/" + artifactId + "/" + version + "/" + artifactId + "-" + version + ".jar";
}
