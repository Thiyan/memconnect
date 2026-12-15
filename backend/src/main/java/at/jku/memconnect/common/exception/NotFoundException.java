package at.jku.memconnect.common.exception;

/** Throw when an entity doesn't exist; returns HTTP 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    public NotFoundException(String entity, Object id) {
        super(entity + " with id " + id + " not found");
    }
}
