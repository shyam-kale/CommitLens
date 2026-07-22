package com.commitlens.core.review;

import com.commitlens.core.common.exception.AccessDeniedException;
import com.commitlens.core.common.exception.ResourceNotFoundException;
import com.commitlens.core.pullrequest.PullRequest;
import com.commitlens.core.pullrequest.PullRequestService;
import com.commitlens.core.review.dto.SubmitReviewRequest;
import com.commitlens.core.user.User;
import com.commitlens.core.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final PullRequestService pullRequestService;
    private final UserRepository userRepository;

    @Transactional
    public Review submit(Long pullRequestId, Long reviewerId, SubmitReviewRequest request) {
        PullRequest pr = pullRequestService.getByIdOrThrow(pullRequestId);

        if (pr.getAuthor().getId().equals(reviewerId)) {
            throw new AccessDeniedException("You cannot review your own pull request");
        }

        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> ResourceNotFoundException.of("User", reviewerId));

        Review review = Review.builder()
                .pullRequest(pr)
                .reviewer(reviewer)
                .state(request.state())
                .summary(request.summary())
                .build();

        return reviewRepository.save(review);
    }

    @Transactional(readOnly = true)
    public List<Review> listForPullRequest(Long pullRequestId) {
        return reviewRepository.findByPullRequest_IdOrderBySubmittedAtDesc(pullRequestId);
    }
}
