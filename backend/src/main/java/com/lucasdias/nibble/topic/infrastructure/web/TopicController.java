package com.lucasdias.nibble.topic.infrastructure.web;

import com.lucasdias.nibble.topic.application.TopicService;
import com.lucasdias.nibble.topic.infrastructure.web.dto.CreateTopicRequest;
import com.lucasdias.nibble.topic.infrastructure.web.dto.TopicResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class TopicController {
    private final TopicService topicService;

    @PostMapping("/topics")
    @ResponseStatus(HttpStatus.CREATED)
    public TopicResponse create(
            @AuthenticationPrincipal Long userId,
            @RequestHeader("X-OpenRouter-Key") String apiKey,
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String language,
            @Valid @RequestBody CreateTopicRequest request) {

        return TopicResponse.from(topicService.findOrGenerateTopic(userId, request.title(), language, apiKey));
    }
}
