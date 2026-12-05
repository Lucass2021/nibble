package com.lucasdias.nibble.dtos.llm;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record OpenRouterResponseDTO(@NotEmpty List<OpenRouterChoiceDTO> choices) {}
