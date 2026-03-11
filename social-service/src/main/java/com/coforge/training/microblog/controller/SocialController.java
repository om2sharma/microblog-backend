package com.coforge.training.microblog.controller;

import com.coforge.training.microblog.dto.FollowResponse;
import com.coforge.training.microblog.dto.LikeToggleResponse;
import com.coforge.training.microblog.exception.BadRequestException;
import com.coforge.training.microblog.service.SocialService;
import com.coforge.training.microblog.util.RequestUser;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class SocialController {

    private final SocialService socialService;

    @PostMapping("/tweets/{tweetId}/like")
    public ResponseEntity<LikeToggleResponse> toggleLike(
            @PathVariable Long tweetId,
            HttpServletRequest httpRequest
    ) {
        Long userId = RequestUser.getUserId(httpRequest);
        if (userId == null) throw new BadRequestException("Missing X-User-Id");
        LikeToggleResponse resp = socialService.toggleLike(userId, tweetId);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/follow/{userId}")
    public ResponseEntity<FollowResponse> toggleFollow(
            @PathVariable("userId") Long targetUserId,
            HttpServletRequest httpRequest
    ) {
        Long followerId = RequestUser.getUserId(httpRequest);
        if (followerId == null) throw new BadRequestException("Missing X-User-Id");
        FollowResponse resp = socialService.toggleFollow(followerId, targetUserId);
        return ResponseEntity.ok(resp);
    }
}