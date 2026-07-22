package com.commitlens.core.check.dto;

import com.commitlens.core.check.CheckStatus;

import java.time.Instant;

public record CheckResponse(Long id, String name, CheckStatus status, String detailsUrl, Instant startedAt, Instant completedAt) {
}
