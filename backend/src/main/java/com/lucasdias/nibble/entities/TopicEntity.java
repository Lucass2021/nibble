package com.lucasdias.nibble.entities;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "topics")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TopicEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private UserEntity user;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String language;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "topic", cascade = CascadeType.ALL)
    @OrderBy("position")
    private List<PostEntity> posts = new ArrayList<>();

    public TopicEntity(UserEntity user, String title, String language) {
        this.user = user;
        this.title = title;
        this.language = language;
    }

    public void addPost(
            PostEntity.Type type, Map<String, Object> content, Map<String, Object> answer, String explanation) {
        PostEntity post = new PostEntity(this, posts.size(), type, content, answer, explanation);
        posts.add(post);
    }
}
