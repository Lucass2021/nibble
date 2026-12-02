package com.lucasdias.nibble.user.infrastructure.web;

import com.lucasdias.nibble.user.domain.User;
import com.lucasdias.nibble.user.domain.UserNotFoundException;
import com.lucasdias.nibble.user.domain.UserRepository;
import com.lucasdias.nibble.user.infrastructure.web.dto.MeResponse;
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
    public MeResponse me(@AuthenticationPrincipal Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException());

        return new MeResponse(user.getId(), user.getEmail());
    }
}
