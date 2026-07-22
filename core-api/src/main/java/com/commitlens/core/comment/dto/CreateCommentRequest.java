package com.commitlens.core.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommentRequest(
        String filePath,
        Integer lineNumber,
        Long threadId,
        @NotBlank(message = "Comment body cannot be empty")
        @Size(max = 10000)
        String body
) {
}
