package com.commitlens.core.repository.dto;

import com.commitlens.core.repository.RepositoryVisibility;
import com.commitlens.core.user.dto.UserSummaryDto;

import java.time.Instant;

public record RepositoryResponse(
        Long id,
        String name,
        String description,
        RepositoryVisibility visibility,
        String defaultBranch,
        UserSummaryDto owner,
        Instant createdAt,
        int starCount,
        String topics
) {
}
