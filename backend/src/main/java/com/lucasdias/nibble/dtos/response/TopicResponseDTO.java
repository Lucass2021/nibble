package com.lucasdias.nibble.dtos.response;

import com.lucasdias.nibble.entities.TopicEntity;
import java.util.List;

public record TopicResponseDTO(
        Long id, String title, String language, List<CardResponseDTO> cards, List<QuestionResponseDTO> questions) {
    public static TopicResponseDTO from(TopicEntity topic) {
        return new TopicResponseDTO(
                topic.getId(),
                topic.getTitle(),
                topic.getLanguage(),
                topic.getCards().stream().map(CardResponseDTO::from).toList(),
                topic.getQuestions().stream().map(QuestionResponseDTO::from).toList());
    }
}
