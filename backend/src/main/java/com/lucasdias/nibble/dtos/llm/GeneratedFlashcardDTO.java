package com.lucasdias.nibble.dtos.llm;

import jakarta.validation.constraints.NotBlank;

public record GeneratedFlashcardDTO(
        @NotBlank String front, @NotBlank String back) {}
