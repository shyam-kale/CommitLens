package com.commitlens.core.pullrequest;

import com.commitlens.core.diffclient.FileDiff;
import com.commitlens.core.pullrequest.dto.CreatePullRequestWithFilesRequest;
import com.commitlens.core.pullrequest.dto.MergePullRequestResponse;
import com.commitlens.core.pullrequest.dto.PullRequestResponse;
import com.commitlens.core.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/repositories/{repositoryId}/pulls")
@RequiredArgsConstructor
@Tag(name = "Pull Requests", description = "Create, review, and merge pull requests")
public class PullRequestController {

    private final PullRequestService pullRequestService;
    private final PullRequestMapper pullRequestMapper;

    @PostMapping
    public ResponseEntity<PullRequestResponse> create(
            @PathVariable Long repositoryId,
            @AuthenticationPrincipal AuthenticatedUser principal,
            @Valid @RequestBody CreatePullRequestWithFilesRequest request) {

        PullRequest pr = pullRequestService.create(
                repositoryId, principal.id(), request.pullRequest(), request.files());

        return ResponseEntity.status(HttpStatus.CREATED).body(pullRequestMapper.toResponse(pr));
    }

    @GetMapping
    public ResponseEntity<List<PullRequestResponse>> list(
            @PathVariable Long repositoryId,
            @RequestParam(required = false) PullRequestStatus status) {

        List<PullRequestResponse> responses = pullRequestService.list(repositoryId, status).stream()
                .map(pullRequestMapper::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{number}")
    public ResponseEntity<PullRequestResponse> getByNumber(
            @PathVariable Long repositoryId, @PathVariable Integer number) {

        PullRequest pr = pullRequestService.getByRepositoryAndNumber(repositoryId, number);
        return ResponseEntity.ok(pullRequestMapper.toResponse(pr));
    }

    @GetMapping("/{number}/diff")
    public ResponseEntity<List<FileDiff>> getDiff(
            @PathVariable Long repositoryId, @PathVariable Integer number) {

        PullRequest pr = pullRequestService.getByRepositoryAndNumber(repositoryId, number);
        return ResponseEntity.ok(pullRequestService.getDiffs(pr.getId()));
    }

    @PostMapping("/{number}/merge")
    public ResponseEntity<MergePullRequestResponse> merge(
            @PathVariable Long repositoryId,
            @PathVariable Integer number,
            @AuthenticationPrincipal AuthenticatedUser principal) {

        PullRequest pr = pullRequestService.getByRepositoryAndNumber(repositoryId, number);
        PullRequest merged = pullRequestService.merge(pr.getId(), principal.id());

        return ResponseEntity.ok(new MergePullRequestResponse(
                merged.getId(), merged.getStatus().name(), "synthetic-merge-commit"));
    }

    @PostMapping("/{number}/close")
    public ResponseEntity<PullRequestResponse> close(
            @PathVariable Long repositoryId,
            @PathVariable Integer number,
            @AuthenticationPrincipal AuthenticatedUser principal) {

        PullRequest pr = pullRequestService.getByRepositoryAndNumber(repositoryId, number);
        PullRequest closed = pullRequestService.close(pr.getId(), principal.id());
        return ResponseEntity.ok(pullRequestMapper.toResponse(closed));
    }
}
