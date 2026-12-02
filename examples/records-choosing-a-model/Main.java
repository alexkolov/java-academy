public class Main {

    public static void main(String[] args) {
        ClaimReport report = new ClaimReport("P-1001", "Water damage in the kitchen", 185000);
        Claim claim = new Claim("C-7", report);
        IO.println(claim);

        claim.startReview();
        IO.println(claim);

        claim.decide(true);
        IO.println(claim);

        // claim.startReview();   // remove the // – an approved claim can't go back to review
    }
}
