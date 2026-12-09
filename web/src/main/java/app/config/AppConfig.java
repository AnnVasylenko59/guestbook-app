package app.config;

import app.core.port.CatalogRepositoryPort;
import app.core.port.CommentRepositoryPort;
import app.core.port.UserRepositoryPort;
import app.core.service.BookService;
import app.core.service.CommentService;
import app.core.service.UserService;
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

    @Bean
    public UserService userService(UserRepositoryPort userRepositoryPort) {
        return new UserService(userRepositoryPort);
    }
}