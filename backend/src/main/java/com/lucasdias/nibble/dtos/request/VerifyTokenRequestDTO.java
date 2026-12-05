package com.lucasdias.nibble.dtos.request;

import jakarta.validation.constraints.NotBlank;

public record VerifyTokenRequestDTO(@NotBlank String token) {}
