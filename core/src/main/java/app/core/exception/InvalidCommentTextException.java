package app.core.exception;

public class InvalidCommentTextException extends RuntimeException {
    public InvalidCommentTextException(String message) {
        super(message);
    }
}