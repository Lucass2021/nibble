package com.lucasdias.nibble.topic.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.lucasdias.nibble.TestcontainersConfiguration;
import com.lucasdias.nibble.topic.domain.*;
import com.lucasdias.nibble.user.domain.User;
import com.lucasdias.nibble.user.domain.UserRepository;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "jwt.secret=dGVzdC1vbmx5LWp3dC1zZWNyZXQtbm90LWZvci1wcm9kdWN0aW9u")
class TopicServiceConcurrencyTest {
    private static final String EMAIL = "concurrency@email.com";
    private static final String TITLE = "Kotlin";
    private static final String LANGUAGE = "en";
    private static final String API_KEY = "sk-test";

    @Autowired
    private TopicService topicService;

    @Autowired
    private UserRepository userRepository;

    @MockitoBean
    private LlmClient llmClient;

    @Test
    void findOrGenerateTopic_sameTopicTwiceAtOnce_savesOnlyOne() throws Exception {
        User user = userRepository.save(new User(EMAIL));

        GeneratedTopic generatedTopic = new GeneratedTopic(
                List.of(new GeneratedCard("What is val?", "A read-only variable.")),
                List.of(new GeneratedQuestion(
                        "Which keyword declares a read-only variable?",
                        List.of("val", "var", "let", "const"),
                        0,
                        "val cannot be reassigned.")));

        CountDownLatch bothInsideLlm = new CountDownLatch(2);

        when(llmClient.generate(TITLE, LANGUAGE, API_KEY)).thenAnswer(invocation -> {
            bothInsideLlm.countDown();
            bothInsideLlm.await(5, TimeUnit.SECONDS);
            return generatedTopic;
        });

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<Topic> first =
                    executor.submit(() -> topicService.findOrGenerateTopic(user.getId(), TITLE, LANGUAGE, API_KEY));
            Future<Topic> second =
                    executor.submit(() -> topicService.findOrGenerateTopic(user.getId(), TITLE, LANGUAGE, API_KEY));

            assertEquals(first.get().getId(), second.get().getId());
        }
    }
}
