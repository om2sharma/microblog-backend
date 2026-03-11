package com.coforge.training.microblog.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Entity
@Table(
    name = "tweets",
    indexes = {
        @Index(name = "idx_tweets_author", columnList = "author_id"),
        @Index(name = "idx_tweets_created_at", columnList = "created_at"),
        @Index(name = "idx_tweets_parent_tweet", columnList = "parent_tweet_id")
    }
)
public class Tweet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tweet_id")
    private Long id;

    @NotBlank
    @Size(min = 1, max = 280)
    @Column(name = "content", nullable = false, length = 280)
    private String content;

    // 🚩 Microservices: store user reference as scalar ID
    @Column(name = "author_id", nullable = false)
    private Long authorId;

    // Optional reply/thread
    @Column(name = "parent_tweet_id")
    private Long parentTweetId;


    // Retweet points to the ORIGINAL tweet id (not the intermediate)
    @Column(name = "retweet_of_id")
    private Long retweetOfId;

    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}