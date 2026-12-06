CREATE TABLE IF NOT EXISTS users (
    id    UUID         PRIMARY KEY,
    name  VARCHAR(64)  NOT NULL,
    age   INT          NOT NULL DEFAULT 0
);
