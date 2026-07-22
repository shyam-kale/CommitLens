package com.commitlens.core.review.dto;

import com.commitlens.core.review.ReviewState;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubmitReviewRequest(
        @NotNull(message = "Review state is required") ReviewState state,
        @Size(max = 5000) String summary
) {
}
