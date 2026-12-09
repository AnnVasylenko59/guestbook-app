CREATE TABLE books (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       title VARCHAR(255) NOT NULL,
                       author VARCHAR(255) NOT NULL,
                       pub_year INT NOT NULL
);

CREATE TABLE users (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       username VARCHAR(100) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       role VARCHAR(50) NOT NULL
);

CREATE TABLE comments (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          text TEXT NOT NULL,
                          created_at TIMESTAMP NOT NULL,
                          book_id BIGINT NOT NULL,
                          user_id BIGINT NOT NULL,
                          CONSTRAINT fk_comment_book FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE,
                          CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Початкові тестові дані (+20% розширення)
INSERT INTO books (title, author, pub_year) VALUES ('Тигролови', 'Іван Багряний', 1944);
INSERT INTO books (title, author, pub_year) VALUES ('Тіні забутих предків', 'Михайло Коцюбинський', 1912);

INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'ADMIN');
INSERT INTO users (username, password, role) VALUES ('anna_vasylenko', 'pass123', 'USER');

INSERT INTO comments (text, created_at, book_id, user_id) VALUES ('Чудова книга про незламність духу!', CURRENT_TIMESTAMP, 1, 2);