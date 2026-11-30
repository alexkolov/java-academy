/** Domain exception: a business rule was violated. The controller turns it into an error message. */
class ClaimException extends RuntimeException {
    ClaimException(String message) {
        super(message);
    }
}
