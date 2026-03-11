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
    name = "follows",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_follows_pair", columnNames = {"follower_id", "following_id"}
    ),
    indexes = {
        @Index(name = "idx_follows_follower", columnList = "follower_id"),
        @Index(name = "idx_follows_following", columnList = "following_id")
    }
)
public class Follow {

    @EmbeddedId
    private FollowId id;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // Convenience accessors (no @Column mapping)
    public Long getFollowerId()  { return id != null ? id.getFollowerId()  : null; }
    public Long getFollowingId() { return id != null ? id.getFollowingId() : null; }

    public static Follow of(Long followerId, Long followingId) {
        return Follow.builder()
                .id(new FollowId(followerId, followingId))
                .build();
    }
}