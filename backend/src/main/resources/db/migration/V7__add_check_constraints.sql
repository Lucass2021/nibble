ALTER TABLE questions ADD CONSTRAINT questions_correct_option_check CHECK (correct_option BETWEEN 0 AND 3);
ALTER TABLE questions ADD CONSTRAINT questions_position_check CHECK (position >= 0);
ALTER TABLE cards ADD CONSTRAINT cards_position_check CHECK (position >= 0);
ALTER TABLE login_tokens ADD CONSTRAINT login_tokens_attempts_check CHECK (attempts >= 0);