package com.commitlens.core.repofile.dto;

import java.time.Instant;

public record FileContentResponse(
        Long id,
        String path,
        String name,
        String content,
        Long size,
        String branch,
        String commitMessage,
        String committedBy,
        Instant committedAt
) {}
