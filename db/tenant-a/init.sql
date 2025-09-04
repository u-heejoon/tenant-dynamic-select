-- DB/권한은 환경변수로 이미 생성됨(MARIADB_DATABASE/USER/PASSWORD).
-- 스키마/데이터 샘플
CREATE TABLE IF NOT EXISTS account (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(80) NOT NULL
);

INSERT INTO account(name) VALUES ('Alice-A'), ('Bob-A'), ('Charlie-A');
