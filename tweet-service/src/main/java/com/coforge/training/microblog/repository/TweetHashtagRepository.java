package com.coforge.training.microblog.repository;

import com.coforge.training.microblog.model.TweetHashtag;
import com.coforge.training.microblog.model.TweetHashtagId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TweetHashtagRepository extends JpaRepository<TweetHashtag, TweetHashtagId> {

    // Hashtag page
    Page<TweetHashtag> findByIdHashtagIdOrderByCreatedAtDesc(Long hashtagId, Pageable pageable);

    // Counts
    long countByIdHashtagId(Long hashtagId);
    long countByIdTweetId(Long tweetId);

    // Existence
    boolean existsByIdTweetIdAndIdHashtagId(Long tweetId, Long hashtagId);

    // For delete cascade in service
    long deleteByIdTweetId(Long tweetId);
}