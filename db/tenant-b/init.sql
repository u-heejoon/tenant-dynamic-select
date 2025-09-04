CREATE TABLE IF NOT EXISTS account (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(80) NOT NULL
);

INSERT INTO account(name) VALUES ('Alice-B'), ('Bob-B'), ('Charlie-B');
