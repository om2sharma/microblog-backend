package com.coforge.training.microblog.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class FollowResponse {
    Long targetUserId;
    boolean following;      // true if now following, false if unfollowed
    long followersCount;    // followers of target user (after toggle)
    long followingCount;    // how many the acting user is following (after toggle)
}