
package app.web;

import app.core.domain.Book;
import app.core.service.BookService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.Year;

@Controller
@RequestMapping("/books")
public class BooksController {

    private static final Logger log =
            LoggerFactory.getLogger(BooksController.class);

    private final BookService bookService;
    private final MailService mailService;

    public BooksController(
            BookService bookService,
            MailService mailService
    ) {
        this.bookService = bookService;
        this.mailService = mailService;
    }

    @GetMapping
    public String getBooks(
            @RequestParam(name = "q", required = false) String query,
            Model model
    ) {
        model.addAttribute(
                "books",
                bookService.findBooks(query, 0, 20)
        );

        model.addAttribute("q", query);

        return "books";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("book", new Book());
        return "book-form";
    }

    @PostMapping("/add")
    public String addBook(
            @ModelAttribute("book") Book book,
            BindingResult result
    ) {

        if (book.getTitle() == null || book.getTitle().isBlank()) {
            result.rejectValue("title", "book.title.required");
        }

        if (book.getAuthor() == null || book.getAuthor().isBlank()) {
            result.rejectValue("author", "book.author.required");
        }

        if (!result.hasFieldErrors("pubYear")
                && (book.getPubYear() < 1000
                || book.getPubYear() > Year.now().getValue())) {
            result.rejectValue("pubYear", "book.pubYear.range");
        }

        if (result.hasErrors()) {
            return "book-form";
        }

        Book saved = bookService.addBook(
                book.getTitle(),
                book.getAuthor(),
                book.getPubYear()
        );

        try {
            mailService.sendNewBookEmail(saved);
        } catch (RuntimeException e) {
            log.error(
                    "Не вдалося надіслати лист про нову книгу",
                    e
            );
        }

        return "redirect:/books";
    }
}
