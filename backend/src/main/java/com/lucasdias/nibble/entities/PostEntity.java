package com.lucasdias.nibble.entities;

import jakarta.persistence.*;
import java.util.Map;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "posts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PostEntity {

    public enum Type {
        CONCEPT,
        CODE,
        MULTIPLE_CHOICE,
        TRUE_FALSE,
        FILL_GAP,
        ORDER,
        MATCH_PAIRS,
        FLASHCARD
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private TopicEntity topic;

    @Column(nullable = false)
    private int position;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Type type;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private Map<String, Object> content;

    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> answer;

    @Column(columnDefinition = "TEXT")
    private String explanation;

    public PostEntity(
            TopicEntity topic,
            int position,
            Type type,
            Map<String, Object> content,
            Map<String, Object> answer,
            String explanation) {
        this.topic = topic;
        this.position = position;
        this.type = type;
        this.content = content;
        this.answer = answer;
        this.explanation = explanation;
    }
}
