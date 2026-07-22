package com.commitlens.core.pullrequest.dto;

public record MergePullRequestResponse(Long pullRequestId, String status, String mergedCommitSha) {
}
