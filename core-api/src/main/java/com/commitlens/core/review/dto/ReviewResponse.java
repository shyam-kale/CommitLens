package com.commitlens.core.review.dto;

import com.commitlens.core.review.ReviewState;
import com.commitlens.core.user.dto.UserSummaryDto;

import java.time.Instant;

public record ReviewResponse(
        Long id,
        UserSummaryDto reviewer,
        ReviewState state,
        String summary,
        Instant submittedAt
) {
}
