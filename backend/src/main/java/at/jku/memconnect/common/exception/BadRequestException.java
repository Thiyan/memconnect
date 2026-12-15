package at.jku.memconnect.common.exception;

/** Throw for invalid input that bean validation can't catch; returns HTTP 400. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
