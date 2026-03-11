package com.coforge.training.microblog.service;

import com.coforge.training.microblog.dto.TweetRequest;
import com.coforge.training.microblog.dto.TweetResponse;
import com.coforge.training.microblog.exception.BadRequestException;
import com.coforge.training.microblog.exception.ResourceNotFoundException;
import com.coforge.training.microblog.model.Hashtag;
import com.coforge.training.microblog.model.Tweet;
import com.coforge.training.microblog.model.TweetHashtag;
import com.coforge.training.microblog.repository.HashtagRepository;
import com.coforge.training.microblog.repository.TweetHashtagRepository;
import com.coforge.training.microblog.repository.TweetRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class TweetService {

    private final TweetRepository tweetRepository;
    private final HashtagRepository hashtagRepository;
    private final TweetHashtagRepository tweetHashtagRepository;

    private static final Pattern HASHTAG_PATTERN = Pattern.compile("#([A-Za-z0-9_]+)");

    @Transactional
    public TweetResponse create(Long authorId, TweetRequest req) {
        if (authorId == null) throw new BadRequestException("Missing X-User-Id");

        Tweet tweet = Tweet.builder()
                .content(req.getContent().trim())
                .authorId(authorId)
                .parentTweetId(req.getParentTweetId())
                .build();
        tweet = tweetRepository.save(tweet);

        List<String> tags = extractHashtags(tweet.getContent());
        if (!tags.isEmpty()) {
            Map<String, Long> tagIdMap = ensureHashtags(tags);
            for (String tag : tags) {
                Long hid = tagIdMap.get(tag.toLowerCase());
                if (!tweetHashtagRepository.existsByIdTweetIdAndIdHashtagId(tweet.getId(), hid)) {
                    tweetHashtagRepository.save(TweetHashtag.of(tweet.getId(), hid));
                }
            }
        }
        return toResponse(tweet, tags);
    }

    public TweetResponse getById(Long id) {
        Tweet t = tweetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tweet not found: " + id));
        List<String> tags = findHashtagsForTweet(t.getId());
        return toResponse(t, tags);
    }

    @Transactional
    public void delete(Long tweetId, Long requesterId) {
        Tweet t = tweetRepository.findById(tweetId)
                .orElseThrow(() -> new ResourceNotFoundException("Tweet not found: " + tweetId));
        if (!Objects.equals(t.getAuthorId(), requesterId)) {
            throw new BadRequestException("You can delete only your own tweet");
        }
        tweetHashtagRepository.deleteByIdTweetId(tweetId);
        tweetRepository.delete(t);
    }

    public Page<TweetResponse> getUserTweets(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Tweet> tweets = tweetRepository.findByAuthorIdOrderByCreatedAtDesc(userId, pageable);
        return tweets.map(t -> toResponse(t, findHashtagsForTweet(t.getId())));
    }

    @Transactional
    public TweetResponse retweet(Long authorId, Long tweetIdToRetweet) {
        if (authorId == null) throw new BadRequestException("Missing X-User-Id");

        Tweet target = tweetRepository.findById(tweetIdToRetweet)
                .orElseThrow(() -> new ResourceNotFoundException("Tweet not found: " + tweetIdToRetweet));

        Long originalId = (target.getRetweetOfId() != null) ? target.getRetweetOfId() : target.getId();

        Tweet original = tweetRepository.findById(originalId)
                .orElseThrow(() -> new ResourceNotFoundException("Original tweet not found: " + originalId));

        Tweet retweet = Tweet.builder()
                .authorId(authorId)
                .content(original.getContent())
                .parentTweetId(null)
                .retweetOfId(originalId)
                .build();
        retweet = tweetRepository.save(retweet);

        List<String> tags = extractHashtags(original.getContent());
        if (!tags.isEmpty()) {
            Map<String, Long> tagIdMap = ensureHashtags(tags);
            for (String tag : tags) {
                Long hid = tagIdMap.get(tag.toLowerCase());
                if (!tweetHashtagRepository.existsByIdTweetIdAndIdHashtagId(retweet.getId(), hid)) {
                    tweetHashtagRepository.save(TweetHashtag.of(retweet.getId(), hid));
                }
            }
        }
        return toResponse(retweet, tags);
    }

    // ---- helpers (kept here because create/retweet need them) ----

    private static List<String> extractHashtags(String content) {
        if (content == null) return List.of();
        Matcher m = HASHTAG_PATTERN.matcher(content);
        List<String> tags = new ArrayList<>();
        while (m.find()) tags.add(m.group(1).toLowerCase());
        return tags;
    }

    private Map<String, Long> ensureHashtags(List<String> tags) {
        Map<String, Long> map = new HashMap<>();
        for (String name : tags) {
            Long id = hashtagRepository.findByName(name)
                    .map(Hashtag::getId)
                    .orElseGet(() -> hashtagRepository.save(Hashtag.builder().name(name).build()).getId());
            map.put(name, id);
        }
        return map;
    }

    private List<String> findHashtagsForTweet(Long tweetId) {
        // MVP: return empty or re-extract from content later if needed.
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
