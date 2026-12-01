package com.lucasdias.nibble.topic.domain;

import com.lucasdias.nibble.user.domain.User;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "topics")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Topic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String language;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "topic", cascade = CascadeType.ALL)
    @OrderBy("position")
    private List<Card> cards = new ArrayList<>();

    @OneToMany(mappedBy = "topic", cascade = CascadeType.ALL)
    @OrderBy("position")
    private List<Question> questions = new ArrayList<>();

    public Topic(User user, String title, String language) {
        this.user = user;
        this.title = title;
        this.language = language;
    }

    public void addCard(String title, String content) {
        Card card = new Card(this, title, cards.size(), content);
        cards.add(card);
    }

    public void addQuestion(String statement, List<String> options, int correctOption, String explanation) {
        Question question = new Question(this, questions.size(), statement, explanation, correctOption, options);
        questions.add(question);
    }
}
