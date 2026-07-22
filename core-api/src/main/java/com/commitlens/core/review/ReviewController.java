package com.commitlens.core.review;

import com.commitlens.core.review.dto.ReviewResponse;
import com.commitlens.core.review.dto.SubmitReviewRequest;
import com.commitlens.core.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pulls/{pullRequestId}/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Approve, request changes, or comment on a pull request")
public class ReviewController {

    private final ReviewService reviewService;
    private final ReviewMapper reviewMapper;

    @PostMapping
    public ResponseEntity<ReviewResponse> submit(
            @PathVariable Long pullRequestId,
            @AuthenticationPrincipal AuthenticatedUser principal,
            @Valid @RequestBody SubmitReviewRequest request) {

        Review review = reviewService.submit(pullRequestId, principal.id(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewMapper.toResponse(review));
    }

    @GetMapping
    public ResponseEntity<List<ReviewResponse>> list(@PathVariable Long pullRequestId) {
        List<ReviewResponse> reviews = reviewService.listForPullRequest(pullRequestId).stream()
                .map(reviewMapper::toResponse)
                .toList();
        return ResponseEntity.ok(reviews);
    }
}
