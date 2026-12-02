package com.lucasdias.nibble.topic.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GeneratedCard(
        @NotBlank @Size(max = GeneratedCard.TITLE_MAX_LENGTH)
        String title,

        @NotBlank String content) {
    public static final int TITLE_MAX_LENGTH = 255;
}
