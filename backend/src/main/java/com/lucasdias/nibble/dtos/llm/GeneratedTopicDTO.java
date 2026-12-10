package com.lucasdias.nibble.dtos.llm;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record GeneratedTopicDTO(
        @NotNull @Size(min = CARD_COUNT, max = CARD_COUNT) List<@Valid GeneratedCardDTO> cards,

        @NotNull @Size(min = QUESTION_COUNT, max = QUESTION_COUNT)
        List<@Valid GeneratedQuestionDTO> questions,

        @NotNull @Size(min = TRUE_FALSE_COUNT, max = TRUE_FALSE_COUNT)
        List<@Valid GeneratedTrueFalseDTO> trueFalse,

        @NotNull @Size(min = FLASHCARD_COUNT, max = FLASHCARD_COUNT)
        List<@Valid GeneratedFlashcardDTO> flashcards) {
    public static final int CARD_COUNT = 5;
    public static final int QUESTION_COUNT = 3;
    public static final int TRUE_FALSE_COUNT = 2;
    public static final int FLASHCARD_COUNT = 2;
}
