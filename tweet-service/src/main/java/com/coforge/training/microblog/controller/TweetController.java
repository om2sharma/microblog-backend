package com.coforge.training.microblog.controller;

import com.coforge.training.microblog.dto.TweetRequest;
import com.coforge.training.microblog.dto.TweetResponse;
import com.coforge.training.microblog.exception.BadRequestException;
import com.coforge.training.microblog.service.TweetService;
import com.coforge.training.microblog.util.RequestUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tweets")
public class TweetController {

    private final TweetService tweetService;

    @PostMapping
    public ResponseEntity<TweetResponse> create(
            @Valid @RequestBody TweetRequest request,
            HttpServletRequest httpRequest
    ) {
        Long userId = RequestUser.getUserId(httpRequest);
        if (userId == null) throw new BadRequestException("Missing X-User-Id");
        return ResponseEntity.ok(tweetService.create(userId, request));
    }

    @GetMapping("/{tweetId}")
    public ResponseEntity<TweetResponse> getById(@PathVariable Long tweetId) {
        return ResponseEntity.ok(tweetService.getById(tweetId));
    }

    @DeleteMapping("/{tweetId}")
    public ResponseEntity<Void> delete(
            @PathVariable Long tweetId,
            HttpServletRequest httpRequest
    ) {
        Long userId = RequestUser.getUserId(httpRequest);
        if (userId == null) throw new BadRequestException("Missing X-User-Id");
        tweetService.delete(tweetId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<TweetResponse>> byUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(tweetService.getUserTweets(userId, page, size));
    }

    @PostMapping("/{tweetId}/retweet")
    public ResponseEntity<TweetResponse> retweet(
            @PathVariable Long tweetId,
            HttpServletRequest httpRequest
    ) {
        Long userId = RequestUser.getUserId(httpRequest);
        if (userId == null) throw new BadRequestException("Missing X-User-Id");
        return ResponseEntity.ok(tweetService.retweet(userId, tweetId));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<TweetResponse>> search(
            @RequestParam("q") String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        // Still not implemented (MVP). Can be wired to a repo method later.
        return ResponseEntity.notFound().build();
    }
}