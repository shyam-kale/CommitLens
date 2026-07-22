package com.commitlens.core.review;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByPullRequest_IdOrderBySubmittedAtDesc(Long pullRequestId);

    long countByPullRequest_IdAndState(Long pullRequestId, ReviewState state);
}
