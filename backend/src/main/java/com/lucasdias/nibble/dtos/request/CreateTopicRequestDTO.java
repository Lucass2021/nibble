package com.lucasdias.nibble.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTopicRequestDTO(
        @NotBlank @Size(max = CreateTopicRequestDTO.TITLE_MAX_LENGTH)
        String title) {
    public static final int TITLE_MAX_LENGTH = 100;
}
