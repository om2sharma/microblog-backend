package com.coforge.training.microblog.controller;

import com.coforge.training.microblog.dto.TweetResponse;
import com.coforge.training.microblog.exception.BadRequestException;
import com.coforge.training.microblog.service.HashtagService;
import com.coforge.training.microblog.util.RequestUser;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class HashtagController {

    private final HashtagService hashtagService;

    @GetMapping("/timeline/home")
    public ResponseEntity<Page<TweetResponse>> home(
            HttpServletRequest httpRequest,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Long userId = RequestUser.getUserId(httpRequest);
        if (userId == null) throw new BadRequestException("Missing X-User-Id");
        return ResponseEntity.ok(hashtagService.homeTimeline(userId, page, size));
    }

    @GetMapping("/timeline/explore")
    public ResponseEntity<Page<TweetResponse>> explore(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(hashtagService.explore(page, size));
    }

    @GetMapping("/hashtags/{hashtag}")
    public ResponseEntity<Page<TweetResponse>> byHashtag(
            @PathVariable String hashtag,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(hashtagService.byHashtag(hashtag, page, size));
    }
}