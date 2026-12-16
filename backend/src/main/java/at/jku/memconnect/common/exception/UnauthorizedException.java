package at.jku.memconnect.common.exception;

/** Throw when login fails or no valid user is present; returns HTTP 401. */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
