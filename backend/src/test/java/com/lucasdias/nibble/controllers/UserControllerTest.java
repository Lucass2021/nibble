package com.lucasdias.nibble.controllers;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lucasdias.nibble.configs.LocaleConfig;
import com.lucasdias.nibble.configs.SecurityConfig;
import com.lucasdias.nibble.entities.UserEntity;
import com.lucasdias.nibble.repositories.UserRepository;
import com.lucasdias.nibble.services.auth.JwtService;
import io.jsonwebtoken.JwtException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@Import({SecurityConfig.class, LocaleConfig.class})
class UserControllerTest {
    private static final String JWT = "fake-jwt";
    private static final String EMAIL = "lucas@email.com";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void me_returnsUserWithValidJwt() throws Exception {
        UserEntity user = new UserEntity(EMAIL);
        ReflectionTestUtils.setField(user, "id", 1L);

        when(jwtService.parseUserId(JWT)).thenReturn(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        mockMvc.perform(get("/me").header("Authorization", "Bearer " + JWT))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value(EMAIL));
    }

    @Test
    void me_returns401WithoutJwt() throws Exception {
        mockMvc.perform(get("/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void me_returns401WhenJwtIsInvalid() throws Exception {
        when(jwtService.parseUserId(JWT)).thenThrow(new JwtException("Invalid JWT"));

        mockMvc.perform(get("/me").header("Authorization", "Bearer " + JWT)).andExpect(status().isUnauthorized());
    }
}
