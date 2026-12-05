package com.lucasdias.nibble.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.lucasdias.nibble.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {"jwt.secret=dGVzdC1vbmx5LWp3dC1zZWNyZXQtbm90LWZvci1wcm9kdWN0aW9u", "spring.mail.port=1"})
@AutoConfigureMockMvc
class AuthIntegrationTest {
    private static final String EMAIL = "smtp-down@email.com";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void magicLink_returns202WhenEmailServerIsDown() throws Exception {
        mockMvc.perform(post("/auth/magic-link")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "email": "%s" }
                                """.formatted(EMAIL)))
                .andExpect(status().isAccepted());
    }
}
