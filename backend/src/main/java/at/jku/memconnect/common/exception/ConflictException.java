package at.jku.memconnect.common.exception;

/** Throw when the request clashes with existing data (e.g. email taken); returns HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
