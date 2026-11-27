/** Entry point for exercise checks: runs every check from Checks.java and reports the results. */
public final class CheckRunner {
  public static void main(String[] args) {
    CheckKit kit = new CheckKit();
    try {
      Checks.define(kit);
    } catch (Throwable t) {
      kit.reportAllFailed("The checks could not start: " + t);
      System.exit(0);
    }
    kit.runAll();
    // Checks that timed out may leave threads behind – don't wait for them.
    System.exit(0);
  }
}
