package com.lucasdias.nibble.dtos.response;

import com.lucasdias.nibble.entities.CardEntity;

public record CardResponseDTO(Long id, String title, String content) {
    public static CardResponseDTO from(CardEntity card) {
        return new CardResponseDTO(card.getId(), card.getTitle(), card.getContent());
    }
}
