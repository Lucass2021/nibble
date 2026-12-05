package com.lucasdias.nibble.dtos.llm;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record GeneratedTopicDTO(
        @NotNull @Size(min = CARD_COUNT, max = CARD_COUNT) List<@Valid GeneratedCardDTO> cards,

        @NotNull @Size(min = QUESTION_COUNT, max = QUESTION_COUNT)
        List<@Valid GeneratedQuestionDTO> questions) {
    public static final int CARD_COUNT = 5;
    public static final int QUESTION_COUNT = 3;
}
