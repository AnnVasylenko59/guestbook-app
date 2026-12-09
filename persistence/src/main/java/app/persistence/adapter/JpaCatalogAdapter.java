
package app.persistence.adapter;

import app.core.domain.Book;
import app.core.domain.Page;
import app.core.domain.PageRequest;
import app.core.port.CatalogRepositoryPort;
import app.persistence.entity.BookEntity;
import app.persistence.repository.BookRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class JpaCatalogAdapter implements CatalogRepositoryPort {

    private final BookRepository bookRepository;

    public JpaCatalogAdapter(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public Page<Book> search(String query, PageRequest request) {

        var pageable = org.springframework.data.domain.PageRequest.of(
                request.getPage(),
                request.getSize()
        );

        org.springframework.data.domain.Page<BookEntity> result;

        if (query == null || query.isBlank()) {
            result = bookRepository.findAll(pageable);
        } else {
            String search = query.trim();

            result = bookRepository
                    .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
                            search,
                            search,
                            pageable
                    );
        }

        List<Book> books = result.getContent()
                .stream()
                .map(this::toDomain)
                .toList();

        return new Page<>(
                books,
                request,
                result.getTotalElements()
        );
    }

    @Override
    public Book findById(long id) {
        return bookRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Override
    public Book add(String title, String author, int pubYear) {

        BookEntity entity = new BookEntity();

        entity.setTitle(title);
        entity.setAuthor(author);
        entity.setPubYear(pubYear);

        return toDomain(bookRepository.save(entity));
    }

    private Book toDomain(BookEntity entity) {
        return new Book(
                entity.getId(),
                entity.getTitle(),
                entity.getAuthor(),
                entity.getPubYear()
        );
    }
}
