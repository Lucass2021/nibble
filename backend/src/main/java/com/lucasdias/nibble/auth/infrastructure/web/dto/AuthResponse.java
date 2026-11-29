package com.lucasdias.nibble.auth.infrastructure.web.dto;

public record AuthResponse(String jwt, String refreshToken) {}
