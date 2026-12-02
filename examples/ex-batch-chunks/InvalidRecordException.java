/** Thrown by the processor for a line that can't be parsed – a candidate for skipping. */
public class InvalidRecordException extends RuntimeException {
    public InvalidRecordException(String message) {
        super(message);
    }
}
