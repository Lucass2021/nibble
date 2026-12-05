package com.lucasdias.nibble.services.llm;

import com.lucasdias.nibble.dtos.llm.GeneratedTopicDTO;

public interface LlmService {
    GeneratedTopicDTO generate(String topic, String language, String apiKey);
}
