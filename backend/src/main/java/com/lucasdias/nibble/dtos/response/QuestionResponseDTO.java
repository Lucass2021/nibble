package com.lucasdias.nibble.dtos.response;

import com.lucasdias.nibble.entities.QuestionEntity;
import java.util.List;

public record QuestionResponseDTO(String statement, String explanation, int correctOption, List<String> options) {
    public static QuestionResponseDTO from(QuestionEntity question) {
        return new QuestionResponseDTO(
                question.getStatement(), question.getExplanation(), question.getCorrectOption(), question.getOptions());
    }
}
