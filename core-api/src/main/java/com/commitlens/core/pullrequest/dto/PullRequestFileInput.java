package com.commitlens.core.pullrequest.dto;

import com.commitlens.core.pullrequest.FileChangeType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** A single file's before/after content, submitted when opening or updating a PR. */
public record PullRequestFileInput(
        @NotBlank String filePath,
        @NotNull FileChangeType changeType,
        String oldContent,
        String newContent
) {
}
