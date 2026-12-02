package com.lucasdias.nibble.user.infrastructure.web;

import com.lucasdias.nibble.user.domain.User;
import com.lucasdias.nibble.user.domain.UserNotFoundException;
import com.lucasdias.nibble.user.domain.UserRepository;
import com.lucasdias.nibble.user.infrastructure.web.dto.MeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    @GetMapping("/me")
    public MeResponse me(@AuthenticationPrincipal Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException());

        return new MeResponse(user.getId(), user.getEmail());
    }
}
