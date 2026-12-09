package app.web;

import app.core.exception.CommentTooOldException;
import app.core.exception.InvalidCommentDeleteException;
import app.core.exception.InvalidCommentTextException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice(annotations = Controller.class)
public class MvcExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(MvcExceptionHandler.class);

    @ExceptionHandler({
            InvalidCommentDeleteException.class,
            CommentTooOldException.class,
            InvalidCommentTextException.class
    })
    public String handleMvcCommentError(RuntimeException ex, RedirectAttributes redirectAttributes) {
        log.warn("MVC comment error redirected: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/403";
    }
}