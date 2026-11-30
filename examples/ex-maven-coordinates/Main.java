void main() {
    IO.println(repositoryPath("org.junit.jupiter:junit-jupiter:6.0.0"));
    IO.println(repositoryPath("junit:junit:4.13.2"));
}

// Turns "groupId:artifactId:version" into the path of the JAR inside a Maven repository.
// Example: "com.google.guava:guava:33.4.0-jre"
//       -> "com/google/guava/guava/33.4.0-jre/guava-33.4.0-jre.jar"
String repositoryPath(String coordinates) {
    // TODO 1: split the coordinates at ":" – there must be exactly 3 parts,
    //         otherwise throw new IllegalArgumentException("Expected groupId:artifactId:version")
    // TODO 2: replace every "." in the groupId with "/"
    // TODO 3: build groupPath/artifactId/version/artifactId-version.jar
    return "";
}
