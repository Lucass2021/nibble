package com.lucasdias.nibble.dtos.llm;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GeneratedCardDTO(
        @NotBlank @Size(max = GeneratedCardDTO.TITLE_MAX_LENGTH)
        String title,

        @NotBlank String content) {
    public static final int TITLE_MAX_LENGTH = 255;
}
