package com.coforge.training.microblog.service;

import com.coforge.training.microblog.dto.TweetResponse;
import com.coforge.training.microblog.exception.BadRequestException;
import com.coforge.training.microblog.exception.ResourceNotFoundException;
import com.coforge.training.microblog.model.Hashtag;
import com.coforge.training.microblog.model.Tweet;
import com.coforge.training.microblog.model.TweetHashtag;
import com.coforge.training.microblog.repository.HashtagRepository;
import com.coforge.training.microblog.repository.TweetHashtagRepository;
import com.coforge.training.microblog.repository.TweetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class HashtagService {

    private final TweetRepository tweetRepository;
    private final HashtagRepository hashtagRepository;
    private final TweetHashtagRepository tweetHashtagRepository;

    public Page<TweetResponse> homeTimeline(Long userId, int page, int size) {
        if (userId == null) throw new BadRequestException("Missing X-User-Id");
        Pageable pageable = PageRequest.of(page, size);
        // MVP: only own tweets. Later: include following IDs from social-service.
        Page<Tweet> tweets = tweetRepository.findByAuthorIdOrderByCreatedAtDesc(userId, pageable);
        return tweets.map(t -> toResponse(t, findHashtagsForTweet(t.getId())));
    }

    public Page<TweetResponse> explore(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Tweet> tweets = tweetRepository.findAllByOrderByCreatedAtDesc(pageable);
        return tweets.map(t -> toResponse(t, findHashtagsForTweet(t.getId())));
    }

    public Page<TweetResponse> byHashtag(String tag, int page, int size) {
        String normalized = tag.toLowerCase();
        Hashtag h = hashtagRepository.findByName(normalized)
                .orElseThrow(() -> new ResourceNotFoundException("Hashtag not found: " + tag));

        Pageable pageable = PageRequest.of(page, size);
        var linkPage = tweetHashtagRepository.findByIdHashtagIdOrderByCreatedAtDesc(h.getId(), pageable);

        List<Long> tweetIds = linkPage.map(TweetHashtag::getTweetId).getContent();
        List<Tweet> tweets = tweetRepository.findAllById(tweetIds);

        Map<Long, Tweet> byId = new HashMap<>();
        for (Tweet t : tweets) byId.put(t.getId(), t);

        List<TweetResponse> responses = new ArrayList<>();
        for (Long id : tweetIds) {
            Tweet t = byId.get(id);
            if (t != null) responses.add(toResponse(t, findHashtagsForTweet(id)));
        }

        return new PageImpl<>(responses, pageable, linkPage.getTotalElements());
    }

    // ---- helpers (kept local to avoid coupling back to TweetService) ----

    private List<String> findHashtagsForTweet(Long tweetId) {
        // MVP: return empty to keep logic simple and consistent with current schema usage.
        // Later: implement join via tweetHashtagRepository -> hashtagRepository to fetch real tags.
        return Collections.emptyList();
    }

    private static TweetResponse toResponse(Tweet t, List<String> tags) {
        return TweetResponse.builder()
                .id(t.getId())
                .authorId(t.getAuthorId())
                .content(t.getContent())
                .parentTweetId(t.getParentTweetId())
                .retweetOfId(t.getRetweetOfId())
                .createdAt(t.getCreatedAt())
                .hashtags(tags == null ? List.of() : tags)
                .build();
    }
}