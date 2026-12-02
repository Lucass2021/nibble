package com.lucasdias.nibble.topic.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTopicRequest(
        @NotBlank @Size(max = CreateTopicRequest.TITLE_MAX_LENGTH)
        String title) {
    public static final int TITLE_MAX_LENGTH = 100;
}
