package com.commitlens.core.comment.dto;

import com.commitlens.core.user.dto.UserSummaryDto;

import java.time.Instant;

public record CommentResponse(
        Long id,
        String filePath,
        Integer lineNumber,
        Long threadId,
        UserSummaryDto author,
        String body,
        Boolean isResolved,
        Instant createdAt
) {
}
