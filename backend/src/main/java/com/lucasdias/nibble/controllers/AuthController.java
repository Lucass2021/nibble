package com.lucasdias.nibble.controllers;

import com.lucasdias.nibble.dtos.request.MagicLinkRequestDTO;
import com.lucasdias.nibble.dtos.request.RefreshTokenRequestDTO;
import com.lucasdias.nibble.dtos.request.VerifyCodeRequestDTO;
import com.lucasdias.nibble.dtos.request.VerifyTokenRequestDTO;
import com.lucasdias.nibble.dtos.response.AuthResponseDTO;
import com.lucasdias.nibble.services.auth.AuthService;
import com.lucasdias.nibble.services.auth.MagicLinkService;
import com.lucasdias.nibble.services.auth.RefreshTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
@Tag(name = "Auth", description = "Passwordless login with magic link or 6-digit code.")
@SecurityRequirements
public class AuthController {

    private final MagicLinkService magicLinkService;
    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/magic-link")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(
            summary = "Send magic link",
            description = "Emails a login link and a 6-digit code. Always returns 202, even if the email is new.")
    public void requestMagicLink(@Valid @RequestBody MagicLinkRequestDTO request) {
        magicLinkService.requestLink(request.email());
    }

    @PostMapping("/verify-token")
    @Operation(
            summary = "Log in with magic link",
            description = "Exchanges the token from the email link for an access token and a refresh token.")
    public AuthResponseDTO verifyToken(@Valid @RequestBody VerifyTokenRequestDTO request) {
        return authService.verifyToken(request.token());
    }

    @PostMapping("/verify-code")
    @Operation(
            summary = "Log in with code",
            description = "Exchanges the 6-digit code from the email for an access token and a refresh token.")
    public AuthResponseDTO verifyCode(@Valid @RequestBody VerifyCodeRequestDTO request) {
        return authService.verifyCode(request.email(), request.code());
    }

    @PostMapping("/refresh")
    @Operation(
            summary = "Refresh tokens",
            description = "Exchanges a valid refresh token for a new pair. The old refresh token stops working.")
    public AuthResponseDTO refresh(@Valid @RequestBody RefreshTokenRequestDTO request) {
        return authService.refresh(request.refreshToken());
    }

    @PostMapping("/logout")
    @Operation(summary = "Log out", description = "Revokes the refresh token.")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshTokenRequestDTO request) {
        refreshTokenService.revokeRefreshToken(request.refreshToken());
    }
}
