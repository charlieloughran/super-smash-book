CREATE TABLE friendships
(
    id           bigserial PRIMARY KEY,
    requester_id biginit   NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    addressee_id biginit   NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    accepted     boolean   NOT NULL DEFAULT false,
    created_at   timestamp NOT NULL DEFAULT now(),
--     Confirms the user isn't sending a request to themselves
    CHECK (requester_id <> addressee_id)
);

-- Blocks duplicate friend requests
CREATE UNIQUE INDEX  friendships_pair_unique ON friendships (LEAST(requester_id, addressee_id), GREATEST(requester_id, addressee_id)));