-- MemConnect initial schema
-- pgvector is used later for chatbot embeddings (RAG)
CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE app_user (
    id            BIGSERIAL PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    display_name  VARCHAR(100) NOT NULL,
    role          VARCHAR(30)  NOT NULL
        CHECK (role IN ('CAREGIVER', 'VOLUNTEER', 'PERSON_WITH_DEMENTIA', 'DOCTOR', 'ADMIN')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE category (
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- Knowledge Base articles
CREATE TABLE article (
    id          BIGSERIAL PRIMARY KEY,
    title       VARCHAR(200) NOT NULL,
    summary     VARCHAR(500),
    body        TEXT         NOT NULL,
    source      VARCHAR(300),
    category_id BIGINT REFERENCES category (id),
    author_id   BIGINT REFERENCES app_user (id),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Chunks of articles with embeddings, searched by the chatbot
CREATE TABLE article_chunk (
    id         BIGSERIAL PRIMARY KEY,
    article_id BIGINT NOT NULL REFERENCES article (id) ON DELETE CASCADE,
    content    TEXT   NOT NULL,
    embedding  vector(1536)
);

-- Resource Directory: doctors, care centres, helplines
CREATE TABLE resource (
    id      BIGSERIAL PRIMARY KEY,
    name    VARCHAR(200) NOT NULL,
    type    VARCHAR(50)  NOT NULL,
    city    VARCHAR(100),
    address VARCHAR(300),
    phone   VARCHAR(50),
    website VARCHAR(300)
);
