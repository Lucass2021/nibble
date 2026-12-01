CREATE UNIQUE INDEX uq_topics_user_title_language
    ON topics (user_id, lower(title), language);