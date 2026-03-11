package com.coforge.training.microblog.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class LikeToggleResponse {
    Long tweetId;
    boolean liked;     // true if now liked, false if unliked
    long likeCount;    // total likes for this tweet after toggle
}