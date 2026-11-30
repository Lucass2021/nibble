package com.lucasdias.nibble.topic.infrastructure.web.dto;

import com.lucasdias.nibble.topic.domain.Card;

public record CardResponse(String title, String content) {
    public static CardResponse from(Card card) {
        return new CardResponse(card.getTitle(), card.getContent());
    }
}
