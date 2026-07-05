CREATE TABLE url
(
    id          BIGSERIAL PRIMARY KEY,
    full_url    VARCHAR(2048),
    short_url   VARCHAR(30) UNIQUE,
    expire_date DATE
);