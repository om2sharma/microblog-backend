package com.coforge.training.microblog.repository;

import com.coforge.training.microblog.model.Follow;
import com.coforge.training.microblog.model.FollowId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FollowRepository extends JpaRepository<Follow, FollowId> {

    // Existence
    boolean existsByIdFollowerIdAndIdFollowingId(Long followerId, Long followingId);

    // Counts
    long countByIdFollowerId(Long followerId);
    long countByIdFollowingId(Long followingId);

    // Lists
    List<Follow> findByIdFollowerId(Long followerId);
    List<Follow> findByIdFollowingId(Long followingId);

    // Optional: bulk delete follows by follower (not needed now)
    // long deleteByIdFollowerId(Long followerId);
}