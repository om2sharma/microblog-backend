package com.coforge.training.microblog.repository;

import com.coforge.training.microblog.model.Like;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LikeRepository extends JpaRepository<Like, Long> {

    // Check if a user already liked a tweet
    boolean existsByUserIdAndTweetId(Long userId, Long tweetId);

    // Get the like row to delete (toggle)
    Optional<Like> findByUserIdAndTweetId(Long userId, Long tweetId);

    // Count likes for a tweet (to show on UI)
    long countByTweetId(Long tweetId);

    // Optional: how many likes a user has given
    long countByUserId(Long userId);
}