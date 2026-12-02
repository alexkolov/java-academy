/** Thrown by the step when more records are invalid than the skip limit allows. The job fails. */
public class SkipLimitExceededException extends RuntimeException {
    public SkipLimitExceededException(int skipLimit) {
        super("Skip limit of " + skipLimit + " exceeded");
    }
}
