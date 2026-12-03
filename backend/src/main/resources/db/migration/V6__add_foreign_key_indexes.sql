CREATE INDEX idx_cards_topic_id ON cards (topic_id);
CREATE INDEX idx_questions_topic_id ON questions (topic_id);
CREATE INDEX idx_login_tokens_user_id ON login_tokens (user_id);
CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens (user_id);