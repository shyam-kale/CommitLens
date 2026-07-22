package com.commitlens.core.diffclient;

import java.util.List;

public record FileDiff(
        String filePath,
        String changeType,
        int additions,
        int deletions,
        List<DiffLine> lines
) {
}
