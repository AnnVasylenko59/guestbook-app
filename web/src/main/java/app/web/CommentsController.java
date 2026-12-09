
package app.web;

import app.core.domain.Book;
import app.core.domain.Comment;
import app.core.service.BookService;
import app.core.service.CommentService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Controller
public class CommentsController {

    private final BookService bookService;
    private final CommentService commentService;

    public CommentsController(
            BookService bookService,
            CommentService commentService
    ) {
        this.bookService = bookService;
        this.commentService = commentService;
    }

    @GetMapping("/comments")
    public String getComments(
            @RequestParam(required = false) Long bookId,
            Model model
    ) {

        if (bookId == null) {
            return "redirect:/books";
        }

        Book book = bookService.findBook(bookId);

        if (book == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Book not found"
            );
        }

        List<Comment> comments = commentService
                .findComments(bookId, null, null, 0, 20)
                .getItems();

        model.addAttribute("book", book);
        model.addAttribute("comments", comments);

        return "book-comments";
    }

    @GetMapping("/users/{id}/comments")
    public String userComments(
            @PathVariable Long id,
            Model model
    ) {

        try {
            List<Comment> comments =
                    commentService.getCommentsByUser(id);

            if (comments.isEmpty()) {
                // Порожній список також є коректним результатом.
                model.addAttribute("comments", comments);
                model.addAttribute("username", "Користувач #" + id);
                return "user-comments";
            }

            model.addAttribute("comments", comments);
            model.addAttribute("username", comments.get(0).getAuthor());

            return "user-comments";

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    e.getMessage()
            );
        }
    }

    @PostMapping("/comments")
    public String addComment(
            @RequestParam long bookId,
            @RequestParam String author,
            @RequestParam String text
    ) {

        try {
            commentService.addComment(bookId, author, text);
            return "redirect:/comments?bookId=" + bookId;

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    e.getMessage()
            );
        }
    }

    @PostMapping(value = "/comments", params = "_method=delete")
    public String deleteComment(
            @RequestParam long bookId,
            @RequestParam long commentId
    ) {

        try {
            commentService.delete(bookId, commentId);

            return "redirect:/comments?bookId=" + bookId;

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    e.getMessage()
            );

        } catch (IllegalStateException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    e.getMessage()
            );
        }
    }

    @PostMapping("/comments/delete")
    public String deleteCommentById(
            @RequestParam long bookId,
            @RequestParam long commentId,
            @RequestParam(required = false) java.time.Instant createdAt
    ) {
        commentService.delete(bookId, commentId, createdAt);
        return "redirect:/comments?bookId=" + bookId;
    }
}
