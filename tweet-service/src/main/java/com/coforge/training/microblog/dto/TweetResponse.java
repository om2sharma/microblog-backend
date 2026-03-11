package com.coforge.training.microblog.dto;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;

@Value
@Builder
public class TweetResponse {
    Long id;
    Long authorId;
    String content;
    Long parentTweetId;
    Long retweetOfId;
    Instant createdAt;
    List<String> hashtags; 
}