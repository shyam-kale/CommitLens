package com.commitlens.core.pullrequest.dto;

import com.commitlens.core.pullrequest.PullRequestStatus;
import com.commitlens.core.user.dto.UserSummaryDto;

import java.time.Instant;

public record PullRequestResponse(
        Long id,
        Integer number,
        String title,
        String description,
        UserSummaryDto author,
        String sourceBranch,
        String targetBranch,
        PullRequestStatus status,
        Integer requiredApprovals,
        Instant createdAt,
        Instant updatedAt,
        Instant mergedAt
) {
}
