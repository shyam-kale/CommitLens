package com.commitlens.core.repofile.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpsertFileRequest(
        @NotBlank(message = "File path is required")
        @Size(max = 1024)
        String path,

        String content,

        @NotBlank(message = "Commit message is required")
        @Size(max = 1000)
        String commitMessage,

        String branch
) {}
