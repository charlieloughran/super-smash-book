CREATE TABLE messages(
    id BIGSERIAL PRIMARY KEY,
    sender_id       Long NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    recepient_id    Long NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    message         TEXT NOT NULL,
    is_read         TEXT NOT NULL,
    created_at      TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CHECK (sender_id <> recipient_id)
    );
