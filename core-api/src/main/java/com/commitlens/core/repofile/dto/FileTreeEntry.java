package com.commitlens.core.repofile.dto;

import java.time.Instant;

public record FileTreeEntry(
        Long id,
        String path,
        String name,
        String type,   // "file" or "dir"
        Long size,
        String commitMessage,
        Instant committedAt
) {}
