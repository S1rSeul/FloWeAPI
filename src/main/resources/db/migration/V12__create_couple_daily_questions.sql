CREATE TABLE couple_daily_questions (
    id                 UUID PRIMARY KEY      DEFAULT gen_random_uuid(),
    couple_id          UUID         NOT NULL REFERENCES couples (id) ON DELETE CASCADE,
    question_id        UUID         NOT NULL REFERENCES questions (id) ON DELETE RESTRICT,
    assigned_date      TIMESTAMPTZ         NOT NULL,

    user1_answer       TEXT,
    user2_answer       TEXT,

    user1_answered_at  TIMESTAMPTZ,
    user2_answered_at  TIMESTAMPTZ,

    created_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),

    CONSTRAINT unique_couple_assigned_date UNIQUE (couple_id, assigned_date)
);

CREATE INDEX idx_couple_daily_questions_couple_date
    ON couple_daily_questions (couple_id, assigned_date DESC);