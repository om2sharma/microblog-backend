package com.coforge.training.microblog.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@Entity
@Table(
    name = "tweet_hashtags",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_tweet_hashtag_pair", columnNames = {"tweet_id", "hashtag_id"}
    ),
    indexes = {
        @Index(name = "idx_tweet_hashtags_tweet", columnList = "tweet_id"),
        @Index(name = "idx_tweet_hashtags_hashtag", columnList = "hashtag_id")
    }
)
public class TweetHashtag {

    @EmbeddedId
    private TweetHashtagId id;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // Convenience accessors — no column mapping here
    public Long getTweetId()    { return id != null ? id.getTweetId()    : null; }
    public Long getHashtagId()  { return id != null ? id.getHashtagId()  : null; }

    public static TweetHashtag of(Long tweetId, Long hashtagId) {
        return TweetHashtag.builder()
                .id(new TweetHashtagId(tweetId, hashtagId))
                .build();
    }
}