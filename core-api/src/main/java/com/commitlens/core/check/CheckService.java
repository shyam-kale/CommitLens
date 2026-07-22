package com.commitlens.core.check;

import com.commitlens.core.check.dto.UpsertCheckRequest;
import com.commitlens.core.common.exception.ResourceNotFoundException;
import com.commitlens.core.pullrequest.PullRequest;
import com.commitlens.core.pullrequest.PullRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CheckService {

    private final CheckRepository checkRepository;
    private final PullRequestService pullRequestService;

    /**
     * Creates a new check run or updates an existing one with the same name for
     * this pull request (idempotent, matching how most CI webhooks behave: they
     * repeatedly report status transitions for the same named check).
     */
    @Transactional
    public Check upsert(Long pullRequestId, UpsertCheckRequest request) {
        PullRequest pr = pullRequestService.getByIdOrThrow(pullRequestId);

        Optional<Check> existing = checkRepository.findByPullRequest_Id(pullRequestId).stream()
                .filter(c -> c.getName().equals(request.name()))
                .findFirst();

        Check check = existing.orElseGet(() -> Check.builder()
                .pullRequest(pr)
                .name(request.name())
                .build());

        check.setStatus(request.status());
        check.setDetailsUrl(request.detailsUrl());
        if (request.status() != CheckStatus.PENDING) {
            check.setCompletedAt(Instant.now());
        }

        return checkRepository.save(check);
    }

    @Transactional(readOnly = true)
    public List<Check> listForPullRequest(Long pullRequestId) {
        return checkRepository.findByPullRequest_Id(pullRequestId);
    }
}
