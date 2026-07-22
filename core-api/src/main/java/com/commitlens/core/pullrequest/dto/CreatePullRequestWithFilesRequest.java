package com.commitlens.core.pullrequest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreatePullRequestWithFilesRequest(
        @Valid @NotNull CreatePullRequestRequest pullRequest,
        List<PullRequestFileInput> files
) {
}
