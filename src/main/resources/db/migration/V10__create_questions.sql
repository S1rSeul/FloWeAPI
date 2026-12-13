CREATE TABLE questions (
    id         UUID PRIMARY KEY      DEFAULT gen_random_uuid(),
    text       TEXT         NOT NULL,
    category   VARCHAR(50)  NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_questions_category ON questions (category);