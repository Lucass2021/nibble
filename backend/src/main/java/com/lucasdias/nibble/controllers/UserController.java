package com.lucasdias.nibble.controllers;

import com.lucasdias.nibble.dtos.response.MeResponseDTO;
import com.lucasdias.nibble.entities.UserEntity;
import com.lucasdias.nibble.exceptions.UserNotFoundException;
import com.lucasdias.nibble.repositories.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Users", description = "The logged-in user.")
public class UserController {

    private final UserRepository userRepository;

    @GetMapping("/me")
    @Operation(summary = "Get current user", description = "Returns the id and email of the user in the access token.")
    public MeResponseDTO me(@AuthenticationPrincipal Long userId) {
        UserEntity user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException());

        return new MeResponseDTO(user.getId(), user.getEmail());
    }
}
