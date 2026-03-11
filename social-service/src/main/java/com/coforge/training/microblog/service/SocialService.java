package com.coforge.training.microblog.service;

import com.coforge.training.microblog.dto.FollowResponse;
import com.coforge.training.microblog.dto.LikeToggleResponse;
import com.coforge.training.microblog.exception.BadRequestException;
import com.coforge.training.microblog.model.Follow;
import com.coforge.training.microblog.model.FollowId;
import com.coforge.training.microblog.model.Like;
import com.coforge.training.microblog.repository.FollowRepository;
import com.coforge.training.microblog.repository.LikeRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SocialService {

	private final LikeRepository likeRepository;
	private final FollowRepository followRepository;

	@Transactional
	public LikeToggleResponse toggleLike(Long userId, Long tweetId) {
		if (userId == null)
			throw new BadRequestException("Missing X-User-Id");
		if (tweetId == null || tweetId <= 0)
			throw new BadRequestException("Invalid tweetId");

		boolean liked;
		var existing = likeRepository.findByUserIdAndTweetId(userId, tweetId);
		if (existing.isPresent()) {
			likeRepository.delete(existing.get());
			liked = false;
		} else {
			Like like = Like.builder().userId(userId).tweetId(tweetId).build();
			likeRepository.save(like);
			liked = true;
		}

		long count = likeRepository.countByTweetId(tweetId);
		return LikeToggleResponse.builder().tweetId(tweetId).liked(liked).likeCount(count).build();
	}

	@Transactional
	public FollowResponse toggleFollow(Long followerId, Long targetUserId) {
		if (followerId == null)
			throw new BadRequestException("Missing X-User-Id");
		if (targetUserId == null || targetUserId <= 0)
			throw new BadRequestException("Invalid target user");
		if (followerId.equals(targetUserId))
			throw new BadRequestException("You cannot follow yourself");

		boolean following;

		if (followRepository.existsByIdFollowerIdAndIdFollowingId(followerId, targetUserId)) {
			followRepository.deleteById(new FollowId(followerId, targetUserId));
			following = false;
		} else {
			followRepository.save(Follow.of(followerId, targetUserId));
			following = true;
		}
		// long followersCount = followRepository.countByIdFollowingId(targetUserId);
		long followersCount = followRepository.countByIdFollowingId(followerId);
		long followingCount = followRepository.countByIdFollowerId(followerId);

		return FollowResponse.builder().targetUserId(targetUserId).following(following).followersCount(followersCount)
				.followingCount(followingCount).build();
	}
}