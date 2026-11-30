package com.lucasdias.nibble.topic.infrastructure.web.dto;

import com.lucasdias.nibble.topic.domain.Topic;
import java.util.List;

public record TopicResponse(
        Long id, String title, String language, List<CardResponse> cards, List<QuestionResponse> questions) {
    public static TopicResponse from(Topic topic) {
        return new TopicResponse(
                topic.getId(),
                topic.getTitle(),
                topic.getLanguage(),
                topic.getCards().stream().map(CardResponse::from).toList(),
                topic.getQuestions().stream().map(QuestionResponse::from).toList());
    }
}
