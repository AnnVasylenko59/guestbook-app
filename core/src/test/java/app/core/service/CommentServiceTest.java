package app.core.service;

import app.core.exception.CommentTooOldException;
import app.core.exception.InvalidCommentDeleteException;
import app.core.exception.InvalidCommentTextException;
import app.core.port.CommentRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class CommentServiceTest {

    private CommentRepositoryPort repo;
    private CommentService service;

    @BeforeEach
    void setUp() {
        repo = mock(CommentRepositoryPort.class);
        service = new CommentService(repo);
    }

    @Test
    void delete_shouldThrowInvalidCommentDeleteException_whenIdsAreInvalid() {
        assertThrows(
                InvalidCommentDeleteException.class,
                () -> service.delete(0L, 1L, Instant.now())
        );
        assertThrows(
                InvalidCommentDeleteException.class,
                () -> service.delete(1L, -5L, Instant.now())
        );
        verifyNoInteractions(repo);
    }

    @Test
    void delete_shouldThrowInvalidCommentDeleteException_whenCreatedAtIsNull() {
        assertThrows(
                InvalidCommentDeleteException.class,
                () -> service.delete(1L, 2L, null)
        );
        verifyNoInteractions(repo);
    }

    @Test
    void delete_shouldThrowCommentTooOldException_whenOlderThan24Hours() {
        Instant oldTimestamp = Instant.now().minus(Duration.ofHours(25));

        assertThrows(
                CommentTooOldException.class,
                () -> service.delete(1L, 2L, oldTimestamp)
        );
        verifyNoInteractions(repo);
    }

    @Test
    void delete_shouldCallRepository_whenInputIsValidAndRecent() {
        Instant recentTimestamp = Instant.now().minus(Duration.ofHours(2));

        assertDoesNotThrow(() -> service.delete(1L, 2L, recentTimestamp));
        verify(repo).delete(1L, 2L);
    }

    @Test
    void validateCommentText_shouldThrowWhenBlankOrTooLong() {
        assertThrows(InvalidCommentTextException.class, () -> service.validateCommentText("   "));
        String tooLong = "a".repeat(501);
        assertThrows(InvalidCommentTextException.class, () -> service.validateCommentText(tooLong));
    }
}