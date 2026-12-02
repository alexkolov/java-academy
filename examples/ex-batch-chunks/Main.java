import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<String> file = List.of(
                "KFZ-1001;ACTIVE;480.00",
                "KFZ-1002;ACTIVE;612.40",
                "KFZ-1003;CANCELLED;390.00",
                "KFZ-1004;ACTIVE;10,20",          // invalid premium – should be skipped
                "KFZ-1005;ACTIVE;233.10",
                "KFZ-1006;ACTIVE;799.99",
                "KFZ-1007;ACTIVE;150.00");

        var writer = new PolicyWriter();
        var step = new ChunkStep(3, 2, new PremiumProcessor(), writer);
        StepResult result = step.execute(file);

        IO.println(result);
        IO.println("chunk sizes: " + writer.chunkSizes() + " (expected [2, 2, 1])");
        writer.written().forEach(p -> IO.println("  " + p.policyNumber() + " -> " + p.newPremium()));
    }
}
