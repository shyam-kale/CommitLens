package com.commitlens.core.diffclient;

/** Mirrors the line-level diff structure returned by the Python diff-service. */
public record DiffLine(
        String type,       // CONTEXT | ADDED | REMOVED
        Integer oldLineNo,
        Integer newLineNo,
        String content,
        String highlightedHtml
) {
}
