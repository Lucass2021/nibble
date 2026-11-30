package com.lucasdias.nibble.topic.infrastructure.web.dto;

import com.lucasdias.nibble.topic.domain.Question;
import java.util.List;

public record QuestionResponse(String statement, String explanation, int correctOption, List<String> options) {
    public static QuestionResponse from(Question question) {
        return new QuestionResponse(
                question.getStatement(), question.getExplanation(), question.getCorrectOption(), question.getOptions());
    }
}
