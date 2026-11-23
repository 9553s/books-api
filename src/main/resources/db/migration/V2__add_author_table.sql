CREATE TABLE books_management.authors (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE
);

ALTER TABLE books_management.books
ADD COLUMN author_id BIGINT NOT NULL;

ALTER TABLE books_management.books
ADD CONSTRAINT fk_books_author
FOREIGN KEY (author_id)
REFERENCES books_management.authors(id);

CREATE INDEX idx_books_author_id
ON books_management.books(author_id);