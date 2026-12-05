package com.lucasdias.nibble.dtos.llm;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record OpenRouterRequestDTO(
        String model,
        List<OpenRouterMessageDTO> messages,
        @JsonProperty("response_format") ResponseFormatDTO responseFormat) {}
