package com.lucasdias.nibble.services.llm;

import com.lucasdias.nibble.configs.OpenRouterProperties;
import com.lucasdias.nibble.dtos.llm.*;
import com.lucasdias.nibble.exceptions.InvalidLlmKeyException;
import com.lucasdias.nibble.exceptions.LlmResponseException;
import com.lucasdias.nibble.exceptions.LlmUnavailableException;
import jakarta.validation.Validator;
import java.net.http.HttpClient;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

@Service
public class OpenRouterLlmService implements LlmService {
    private final OpenRouterProperties properties;

    private final RestClient restClient;
    private final JsonMapper jsonMapper;
    private final Validator validator;

    public OpenRouterLlmService(OpenRouterProperties properties, JsonMapper jsonMapper, Validator validator) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(properties.connectTimeout())
                .build();

        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(properties.readTimeout());

        this.restClient = RestClient.builder()
                .baseUrl(properties.baseUrl())
                .requestFactory(factory)
                .build();

        this.properties = properties;
        this.jsonMapper = jsonMapper;
        this.validator = validator;
    }

    @Override
    public GeneratedTopicDTO generate(String topic, String language, String apiKey) {
        String systemPrompt = """
                You create short study content for a mobile learning app.
                The user sends a topic. Reply with JSON only, no markdown, no ```.
                Use exactly this format:
                {
                  "cards": [
                    {"title": "...", "content": "..."}
                  ],
                  "questions": [
                    {
                      "statement": "...",
                      "options": ["...", "...", "...", "..."],
                      "correctOption": 0,
                      "explanation": "..."
                    }
                  ],
                  "trueFalse": [
                    {"statement": "...", "answer": true, "explanation": "..."}
                  ],
                  "flashcards": [
                    {"front": "...", "back": "..."}
                  ]
                }
                Rules:
                - %d cards, each content with at most 3 short sentences.
                - %d questions, each with exactly %d options.
                - correctOption is the index of the right option, starting at 0.
                - %d trueFalse statements. answer is true if the statement is correct, false if it is not.
                - Mix true and false answers. Never make all of them true.
                - %d flashcards. front is a term or a short question; back answers it in at most 2 short sentences.
                - explanation says in one sentence why the answer is right.
                - Write every title, content, front, back, statement, option and explanation in this language: %s.
                """.formatted(
                        GeneratedTopicDTO.CARD_COUNT,
                        GeneratedTopicDTO.QUESTION_COUNT,
                        GeneratedQuestionDTO.OPTION_COUNT,
                        GeneratedTopicDTO.TRUE_FALSE_COUNT,
                        GeneratedTopicDTO.FLASHCARD_COUNT,
                        language);

        OpenRouterMessageDTO systemMessage = new OpenRouterMessageDTO("system", systemPrompt);
        OpenRouterMessageDTO userMessage = new OpenRouterMessageDTO("user", topic);
        OpenRouterRequestDTO openRouterRequest = new OpenRouterRequestDTO(
                properties.model(), List.of(systemMessage, userMessage), new ResponseFormatDTO("json_object"));

        OpenRouterResponseDTO response;

        try {
            response = restClient
                    .post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .body(openRouterRequest)
                    .retrieve()
                    .onStatus(status -> status.isSameCodeAs(HttpStatus.UNAUTHORIZED), (request, errorResponse) -> {
                        throw new InvalidLlmKeyException("Invalid LLM API key");
                    })
                    .body(OpenRouterResponseDTO.class);
        } catch (ResourceAccessException error) {
            throw new LlmUnavailableException("LLM provider did not respond", error);
        }

        if (!validator.validate(response).isEmpty()) {
            throw new LlmResponseException("LLM returned no choices");
        }

        String content = response.choices().get(0).message().content();

        GeneratedTopicDTO generatedTopic;
        try {
            generatedTopic = jsonMapper.readValue(content, GeneratedTopicDTO.class);
        } catch (JacksonException error) {
            throw new LlmResponseException("LLM returned invalid JSON", error);
        }

        if (!validator.validate(generatedTopic).isEmpty()) {
            throw new LlmResponseException("LLM returned content in the wrong format");
        }

        return generatedTopic;
    }
}
