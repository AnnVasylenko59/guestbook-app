package app.core.service;

import app.core.domain.Comment;
import app.core.domain.Page;
import app.core.domain.PageRequest;
import app.core.exception.CommentTooOldException;
import app.core.exception.InvalidCommentDeleteException;
import app.core.exception.InvalidCommentTextException;
import app.core.port.CommentRepositoryPort;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

public class CommentService {

    private static final Duration DELETE_WINDOW =
            Duration.ofHours(24);
    private static final int MAX_COMMENT_LENGTH = 500;

    private final CommentRepositoryPort repo;

    public CommentService(CommentRepositoryPort repo) {
        this.repo = repo;
    }

    public void addComment(long bookId, String author, String text) {
        if (bookId <= 0) {
            throw new IllegalArgumentException("Invalid bookId");
        }

        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author is required");
        }

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Text is required");
        }

        repo.add(bookId, author.trim(), text.trim());
    }

    public Page<Comment> findComments(
            long bookId,
            String author,
            Instant since,
            int page,
            int size
    ) {
        if (bookId <= 0) {
            throw new IllegalArgumentException("Invalid bookId");
        }

        page = Math.max(page, 0);
        size = size <= 0 ? 20 : Math.min(size, 100);

        return repo.list(
                bookId,
                author,
                since,
                new PageRequest(page, size)
        );
    }

    public List<Comment> getCommentsByUser(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid userId");
        }

        return repo.findByUserId(userId);
    }

    public void delete(long bookId, long commentId) {
        Comment comment = repo.findById(bookId, commentId);

        if (comment == null) {
            throw new IllegalArgumentException("Comment not found");
        }

        Duration age = Duration.between(
                comment.getCreatedAt(),
                Instant.now()
        );

        if (age.isNegative()) {
            throw new IllegalStateException(
                    "Comment creation time is in the future"
            );
        }

        if (age.compareTo(DELETE_WINDOW) > 0) {
            throw new IllegalStateException(
                    "Comment can only be deleted within 24 hours"
            );
        }

        repo.delete(bookId, commentId);
    }

    public void delete(long bookId, long commentId, Instant createdAt) {
        if (bookId <= 0 || commentId <= 0) {
            throw new InvalidCommentDeleteException(
                    "Некоректні ідентифікатори bookId або commentId"
            );
        }

        if (createdAt == null) {
            throw new InvalidCommentDeleteException(
                    "Параметр createdAt є обов'язковим"
            );
        }

        Duration age = Duration.between(createdAt, Instant.now());
        if (age.compareTo(DELETE_WINDOW) > 0) {
            throw new CommentTooOldException(
                    "Коментар створено більше ніж 24 години тому і не може бути видалений"
            );
        }

        repo.delete(bookId, commentId);
    }

    public void validateCommentText(String text) {
        if (text == null || text.isBlank()) {
            throw new InvalidCommentTextException("Текст коментаря не може бути порожнім");
        }

        if (text.trim().length() > MAX_COMMENT_LENGTH) {
            throw new InvalidCommentTextException(
                    "Текст коментаря перевищує максимальну довжину (" + MAX_COMMENT_LENGTH + " символів)"
            );
        }
    }
}