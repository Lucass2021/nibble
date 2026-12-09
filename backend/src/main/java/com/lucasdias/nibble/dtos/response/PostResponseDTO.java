package com.lucasdias.nibble.dtos.response;

import com.lucasdias.nibble.entities.PostEntity;
import java.util.Map;

public record PostResponseDTO(Long id, PostEntity.Type type, Map<String, Object> content) {
    public static PostResponseDTO from(PostEntity post) {
        return new PostResponseDTO(post.getId(), post.getType(), post.getContent());
    }
}
