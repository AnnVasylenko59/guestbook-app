package app.web;

import app.core.exception.BookNotFoundException;
import app.core.exception.CommentTooOldException;
import app.core.exception.InvalidCommentDeleteException;
import app.core.exception.InvalidCommentTextException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalApiExceptionHandler.class);

    public record ErrorResponse(String error) {
    }

    @ExceptionHandler(InvalidCommentDeleteException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleInvalidDelete(InvalidCommentDeleteException ex) {
        log.warn("Invalid comment delete request: {}", ex.getMessage());
        return new ErrorResponse(ex.getMessage());
    }

    @ExceptionHandler(CommentTooOldException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleCommentTooOld(CommentTooOldException ex) {
        log.warn("Comment delete rejected (too old): {}", ex.getMessage());
        return new ErrorResponse(ex.getMessage());
    }

    @ExceptionHandler(InvalidCommentTextException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleInvalidCommentText(InvalidCommentTextException ex) {
        log.warn("Invalid comment text: {}", ex.getMessage());
        return new ErrorResponse(ex.getMessage());
    }

    @ExceptionHandler(BookNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleBookNotFound(BookNotFoundException ex) {
        log.info("Book not found: {}", ex.getMessage());
        return new ErrorResponse(ex.getMessage());
    }
}