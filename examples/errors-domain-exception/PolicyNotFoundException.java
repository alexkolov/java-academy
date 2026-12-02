// A domain exception: its name says what went wrong in business terms.
public class PolicyNotFoundException extends RuntimeException {

    public PolicyNotFoundException(String number) {
        super("No policy with number " + number);     // the message, passed on to RuntimeException
    }
}
