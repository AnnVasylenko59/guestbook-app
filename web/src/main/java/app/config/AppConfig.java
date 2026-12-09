package app.config;

import app.core.port.CatalogRepositoryPort;
import app.core.port.CommentRepositoryPort;
import app.core.service.BookService;
import app.core.service.CommentService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public BookService bookService(
            CatalogRepositoryPort catalogRepository
    ) {
        return new BookService(catalogRepository);
    }

    @Bean
    public CommentService commentService(
            CommentRepositoryPort commentRepository
    ) {
        return new CommentService(commentRepository);
    }
}