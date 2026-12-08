package com.lucasdias.nibble.dtos.response;

import com.lucasdias.nibble.entities.QuestionEntity;
import java.util.List;

public record QuestionResponseDTO(Long id, String statement, List<String> options) {
    public static QuestionResponseDTO from(QuestionEntity question) {
        return new QuestionResponseDTO(question.getId(), question.getStatement(), question.getOptions());
    }
}
