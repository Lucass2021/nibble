package com.lucasdias.nibble.dtos.response;

import com.lucasdias.nibble.entities.TopicEntity;
import java.util.List;

public record TopicResponseDTO(Long id, String title, String language, List<PostResponseDTO> posts) {
    public static TopicResponseDTO from(TopicEntity topic) {
        return new TopicResponseDTO(
                topic.getId(),
                topic.getTitle(),
                topic.getLanguage(),
                topic.getPosts().stream().map(PostResponseDTO::from).toList());
    }
}
