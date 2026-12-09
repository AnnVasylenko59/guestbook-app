
package app.persistence.adapter;

import app.core.domain.Comment;
import app.core.domain.Page;
import app.core.domain.PageRequest;
import app.core.port.CommentRepositoryPort;
import app.persistence.entity.CommentEntity;
import app.persistence.repository.BookRepository;
import app.persistence.repository.CommentRepository;
import app.persistence.repository.UserRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Component
@Transactional(readOnly = true)
public class JpaCommentAdapter implements CommentRepositoryPort {

    private final CommentRepository commentRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public JpaCommentAdapter(
            CommentRepository commentRepository,
            BookRepository bookRepository,
            UserRepository userRepository
    ) {
        this.commentRepository = commentRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void add(long bookId, String author, String text) {

        var book = bookRepository.findById(bookId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Book not found")
                );

        var user = userRepository.findByUsername(author)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found: " + author
                        )
                );

        CommentEntity entity = new CommentEntity();

        entity.setBook(book);
        entity.setUser(user);
        entity.setText(text);
        entity.setCreatedAt(LocalDateTime.now(ZoneOffset.UTC));

        commentRepository.save(entity);
    }

    @Override
    public Page<Comment> list(
            long bookId,
            String author,
            Instant since,
            PageRequest request
    ) {

        LocalDateTime sinceDate = since == null
                ? null
                : LocalDateTime.ofInstant(since, ZoneOffset.UTC);

        var pageable = org.springframework.data.domain.PageRequest.of(
                request.getPage(),
                request.getSize()
        );

        var result = commentRepository.searchByBookId(
                bookId,
                author == null || author.isBlank() ? null : author.trim(),
                sinceDate,
                pageable
        );

        List<Comment> comments = result.getContent()
                .stream()
                .map(this::toDomain)
                .toList();

        return new Page<>(
                comments,
                request,
                result.getTotalElements()
        );
    }

    @Override
    public Comment findById(long bookId, long commentId) {

        return commentRepository
                .findByIdAndBook_Id(commentId, bookId)
                .map(this::toDomain)
                .orElse(null);
    }

    @Override
    @Transactional
    public void delete(long bookId, long commentId) {

        CommentEntity entity = commentRepository
                .findByIdAndBook_Id(commentId, bookId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Comment not found")
                );

        commentRepository.delete(entity);
    }

    @Override
    public List<Comment> findByUserId(long userId) {

        return commentRepository
                .findByUser_IdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    private Comment toDomain(CommentEntity entity) {

        return new Comment(
                entity.getId(),
                entity.getBook().getId(),
                entity.getUser().getUsername(),
                entity.getText(),
                entity.getCreatedAt().toInstant(ZoneOffset.UTC)
        );
    }
}
