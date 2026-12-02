package com.lucasdias.nibble.auth.infrastructure.web;

import com.lucasdias.nibble.auth.application.MagicLinkService;
import com.lucasdias.nibble.auth.application.RefreshTokenService;
import com.lucasdias.nibble.auth.infrastructure.security.JwtService;
import com.lucasdias.nibble.auth.infrastructure.web.dto.*;
import com.lucasdias.nibble.user.domain.User;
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
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/magic-link")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(
            summary = "Send magic link",
            description = "Emails a login link and a 6-digit code. Always returns 202, even if the email is new.")
    public void requestMagicLink(@Valid @RequestBody MagicLinkRequest request) {
        magicLinkService.requestLink(request.email());
    }

    @PostMapping("/verify-token")
    @Operation(
            summary = "Log in with magic link",
            description = "Exchanges the token from the email link for an access token and a refresh token.")
    public AuthResponse verifyToken(@Valid @RequestBody VerifyTokenRequest request) {
        User user = magicLinkService.verifyToken(request.token());
        String jwt = jwtService.generate(user);
        String refreshToken = refreshTokenService.createRefreshToken(user);
        return new AuthResponse(jwt, refreshToken);
    }

    @PostMapping("/verify-code")
    @Operation(
            summary = "Log in with code",
            description = "Exchanges the 6-digit code from the email for an access token and a refresh token.")
    public AuthResponse verifyCode(@Valid @RequestBody VerifyCodeRequest request) {
        User user = magicLinkService.verifyCode(request.email(), request.code());
        String jwt = jwtService.generate(user);
        String refreshToken = refreshTokenService.createRefreshToken(user);
        return new AuthResponse(jwt, refreshToken);
    }

    @PostMapping("/refresh")
    @Operation(
            summary = "Refresh tokens",
            description = "Exchanges a valid refresh token for a new pair. The old refresh token stops working.")
    public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        User user = refreshTokenService.consumeRefreshToken(request.refreshToken());
        String jwt = jwtService.generate(user);
        String refreshToken = refreshTokenService.createRefreshToken(user);
        return new AuthResponse(jwt, refreshToken);
    }

    @PostMapping("/logout")
    @Operation(summary = "Log out", description = "Revokes the refresh token.")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshTokenRequest request) {
        refreshTokenService.revokeRefreshToken(request.refreshToken());
    }
}
