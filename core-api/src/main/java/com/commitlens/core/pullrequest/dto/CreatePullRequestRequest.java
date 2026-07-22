package com.commitlens.core.pullrequest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePullRequestRequest(

        @NotBlank(message = "Title is required")
        @Size(max = 255)
        String title,

        @Size(max = 10000)
        String description,

        @NotBlank(message = "Source branch is required")
        String sourceBranch,

        @NotBlank(message = "Target branch is required")
        String targetBranch
) {
}
