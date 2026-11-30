/** A simplified ResponseEntity: status code, body and the Location header (or null). */
record Response(int status, Object body, String location) {}
