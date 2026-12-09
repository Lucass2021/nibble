package com.lucasdias.nibble.dtos.llm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GeneratedTrueFalseDTO(
        @NotBlank String statement,
        @NotNull Boolean answer,
        @NotBlank String explanation) {}
