package com.coforge.training.microblog.repository;

import com.coforge.training.microblog.model.Tweet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TweetRepository extends JpaRepository<Tweet, Long> {

    // User profile tweets
    Page<Tweet> findByAuthorIdOrderByCreatedAtDesc(Long authorId, Pageable pageable);

    // Explore timeline (global latest)
    Page<Tweet> findAllByOrderByCreatedAtDesc(Pageable pageable);

    // Threads (load replies)
    Page<Tweet> findByParentTweetIdOrderByCreatedAtAsc(Long parentTweetId, Pageable pageable);

    // Optional: search content (simple LIKE; use lower() in service for case-insensitive)
    Page<Tweet> findByContentContainingIgnoreCase(String q, Pageable pageable);

    long countByAuthorId(Long authorId);
}