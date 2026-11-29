package com.lucasdias.nibble.auth.infrastructure.web;

import com.lucasdias.nibble.auth.application.MagicLinkService;
import com.lucasdias.nibble.auth.application.RefreshTokenService;
import com.lucasdias.nibble.auth.infrastructure.security.JwtService;
import com.lucasdias.nibble.auth.infrastructure.web.dto.*;
import com.lucasdias.nibble.user.domain.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final MagicLinkService magicLinkService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/auth/magic-link")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void requestMagicLink(@Valid @RequestBody MagicLinkRequest request) {
        magicLinkService.requestLink(request.email());
    }

    @PostMapping("/auth/verify-token")
    public AuthResponse verifyToken(@Valid @RequestBody VerifyTokenRequest request) {
        User user = magicLinkService.verifyToken(request.token());
        String jwt = jwtService.generate(user);
        String refreshToken = refreshTokenService.createRefreshToken(user);
        return new AuthResponse(jwt, refreshToken);
    }

    @PostMapping("/auth/verify-code")
    public AuthResponse verifyCode(@Valid @RequestBody VerifyCodeRequest request) {
        User user = magicLinkService.verifyCode(request.email(), request.code());
        String jwt = jwtService.generate(user);
        String refreshToken = refreshTokenService.createRefreshToken(user);
        return new AuthResponse(jwt, refreshToken);
    }

    @PostMapping("/auth/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        User user = refreshTokenService.consumeRefreshToken(request.refreshToken());
        String jwt = jwtService.generate(user);
        String refreshToken = refreshTokenService.createRefreshToken(user);
        return new AuthResponse(jwt, refreshToken);
    }

    @PostMapping("/auth/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshTokenRequest request) {
        refreshTokenService.revokeRefreshToken(request.refreshToken());
    }
}
