-- Flyway Migration V1: Create authors and books schema for MySQL (compatible with H2 MODE=MySQL in tests)

CREATE TABLE authors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    bio VARCHAR(300)
);

CREATE TABLE books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    author_id BIGINT,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(120) NOT NULL,
    isbn VARCHAR(40) NOT NULL UNIQUE,
    category VARCHAR(80) NOT NULL,
    published_year INT NOT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_books_author FOREIGN KEY (author_id) REFERENCES authors(id)
);

CREATE INDEX idx_books_author ON books(author);
CREATE INDEX idx_books_category ON books(category);
CREATE INDEX idx_books_published_year ON books(published_year);

-- Seed initial authors and books
INSERT INTO authors (name, bio) VALUES
    ('Robert Martin', 'Software craftsmanship and clean architecture educator'),
    ('Joshua Bloch', 'Java platform API designer and author'),
    ('Craig Walls', 'Enterprise Spring Framework author and speaker');

INSERT INTO books (author_id, title, author, isbn, category, published_year, available) VALUES
    (1, 'Clean Code Handbook', 'Robert Martin', '978-0-306-40615-7', 'Software Engineering', 2019, TRUE),
    (2, 'Modern Java Patterns', 'Joshua Bloch', '0-306-40615-2', 'Java', 2021, TRUE),
    (2, 'Java Concurrency Guide', 'Joshua Bloch', '978-1-86197-876-9', 'Java', 2023, TRUE),
    (3, 'Spring Boot Fundamentals', 'Craig Walls', '978-0-14-044913-6', 'Spring Boot', 2022, TRUE),
    (3, 'Cloud Native Spring', 'Craig Walls', '978-0-596-52068-7', 'Architecture', 2024, FALSE);
