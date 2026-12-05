package com.lucasdias.nibble.dtos.response;

import com.lucasdias.nibble.entities.CardEntity;

public record CardResponseDTO(String title, String content) {
    public static CardResponseDTO from(CardEntity card) {
        return new CardResponseDTO(card.getTitle(), card.getContent());
    }
}
