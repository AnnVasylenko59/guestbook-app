
package app.persistence.repository;

import app.persistence.entity.CommentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface CommentRepository
        extends JpaRepository<CommentEntity, Long> {

    @Query("""
        SELECT c FROM CommentEntity c
        WHERE c.book.id = :bookId
          AND (:author IS NULL OR
               LOWER(c.user.username) LIKE
               LOWER(CONCAT('%', :author, '%')))
          AND (:since IS NULL OR c.createdAt >= :since)
        ORDER BY c.createdAt DESC
        """)
    Page<CommentEntity> searchByBookId(
            @Param("bookId") Long bookId,
            @Param("author") String author,
            @Param("since") LocalDateTime since,
            Pageable pageable
    );

    List<CommentEntity> findByUser_IdOrderByCreatedAtDesc(
            Long userId
    );

    Optional<CommentEntity> findByIdAndBook_Id(
            Long commentId,
            Long bookId
    );
}
