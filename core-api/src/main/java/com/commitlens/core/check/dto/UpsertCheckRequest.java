package com.commitlens.core.check.dto;

import com.commitlens.core.check.CheckStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Submitted by CI systems (e.g. a GitHub Actions / Jenkins webhook) to report status. */
public record UpsertCheckRequest(
        @NotBlank(message = "Check name is required") String name,
        @NotNull(message = "Status is required") CheckStatus status,
        String detailsUrl
) {
}
