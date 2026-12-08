package com.lucasdias.nibble.dtos.request;

import com.lucasdias.nibble.dtos.llm.GeneratedQuestionDTO;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AnswerRequestDTO(
        @NotNull @Min(0) @Max(GeneratedQuestionDTO.OPTION_COUNT - 1)
        Integer option) {}
