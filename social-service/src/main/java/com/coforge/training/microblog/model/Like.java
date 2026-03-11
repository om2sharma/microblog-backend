package com.coforge.training.microblog.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Entity
@Table(
    name = "likes",
    uniqueConstraints = @UniqueConstraint(name = "uq_likes_user_tweet", columnNames = {"user_id", "tweet_id"}),
    indexes = {
        @Index(name = "idx_likes_user", columnList = "user_id"),
        @Index(name = "idx_likes_tweet", columnList = "tweet_id")
    }
)
public class Like {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "like_id")
    private Long id;

    @NotNull
    @Column(name = "user_id", nullable = false)
    private Long userId;   // from identity-service

    @NotNull
    @Column(name = "tweet_id", nullable = false)
    private Long tweetId;  // from tweet-service

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}