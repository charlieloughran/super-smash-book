CREATE TABLE likes (
  id bigserial PRIMARY KEY,
  user_id bigint REFERENCES users(id) ON DELETE SET NULL,
  post_id bigint REFERENCES posts(id) ON DELETE SET NULL
);