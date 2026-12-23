CREATE TABLE authors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    bio VARCHAR(300)
);

CREATE TABLE books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    author_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    isbn VARCHAR(40) NOT NULL UNIQUE,
    category VARCHAR(80) NOT NULL,
    published_year INT NOT NULL,
    available_copies INT NOT NULL DEFAULT 1,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_books_author FOREIGN KEY (author_id) REFERENCES authors(id)
);

CREATE TABLE loans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id BIGINT NOT NULL,
    borrower_name VARCHAR(120) NOT NULL,
    borrowed_at VARCHAR(40) NOT NULL,
    status VARCHAR(25) NOT NULL,
    CONSTRAINT fk_loans_book FOREIGN KEY (book_id) REFERENCES books(id)
);

CREATE INDEX idx_books_author_id ON books(author_id);
CREATE INDEX idx_books_published_year ON books(published_year);
CREATE INDEX idx_loans_book_id ON loans(book_id);

INSERT INTO authors (name, bio) VALUES
    ('Robert Martin', 'Software craftsmanship and clean architecture educator'),
    ('Joshua Bloch', 'Java platform API designer and author'),
    ('Craig Walls', 'Enterprise Spring Framework author and speaker');

INSERT INTO books (author_id, title, isbn, category, published_year, available_copies, version) VALUES
    (1, 'Clean Code Handbook', '978-0-306-40615-7', 'Software Engineering', 2019, 3, 0),
    (2, 'Modern Java Patterns', '0-306-40615-2', 'Java', 2021, 2, 0),
    (2, 'Java Concurrency Guide', '978-1-86197-876-9', 'Java', 2023, 1, 0),
    (3, 'Spring Boot Fundamentals', '978-0-14-044913-6', 'Spring Boot', 2022, 4, 0),
    (3, 'Cloud Native Spring', '978-0-596-52068-7', 'Architecture', 2024, 2, 0);
