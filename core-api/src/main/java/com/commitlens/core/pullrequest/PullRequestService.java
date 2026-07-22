package com.commitlens.core.pullrequest;

import com.commitlens.core.branch.Branch;
import com.commitlens.core.branch.BranchRepository;
import com.commitlens.core.check.CheckRepository;
import com.commitlens.core.check.CheckStatus;
import com.commitlens.core.common.exception.ConflictException;
import com.commitlens.core.common.exception.ResourceNotFoundException;
import com.commitlens.core.diffclient.DiffRequest;
import com.commitlens.core.diffclient.DiffServiceClient;
import com.commitlens.core.diffclient.FileDiff;
import com.commitlens.core.pullrequest.dto.CreatePullRequestRequest;
import com.commitlens.core.pullrequest.dto.PullRequestFileInput;
import com.commitlens.core.repository.GitRepository;
import com.commitlens.core.repository.RepositoryService;
import com.commitlens.core.review.ReviewRepository;
import com.commitlens.core.review.ReviewState;
import com.commitlens.core.user.User;
import com.commitlens.core.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PullRequestService {

    private final PullRequestRepository pullRequestRepository;
    private final PullRequestFileRepository fileRepository;
    private final BranchRepository branchRepository;
    private final ReviewRepository reviewRepository;
    private final CheckRepository checkRepository;
    private final UserRepository userRepository;
    private final RepositoryService repositoryService;
    private final DiffServiceClient diffServiceClient;

    @Transactional
    public PullRequest create(Long repositoryId, Long authorId, CreatePullRequestRequest request,
                               List<PullRequestFileInput> files) {

        GitRepository repository = repositoryService.getByIdOrThrow(repositoryId);
        repositoryService.assertCanWrite(repositoryId, authorId);

        branchRepository.findByRepository_IdAndName(repositoryId, request.sourceBranch())
                .orElseThrow(() -> new ResourceNotFoundException("Source branch '" + request.sourceBranch() + "' does not exist"));
        branchRepository.findByRepository_IdAndName(repositoryId, request.targetBranch())
                .orElseThrow(() -> new ResourceNotFoundException("Target branch '" + request.targetBranch() + "' does not exist"));

        if (request.sourceBranch().equals(request.targetBranch())) {
            throw new ConflictException("Source and target branches must be different");
        }

        User author = userRepository.findById(authorId)
                .orElseThrow(() -> ResourceNotFoundException.of("User", authorId));

        int nextNumber = pullRequestRepository.findMaxNumberForRepository(repositoryId) + 1;

        PullRequest pullRequest = PullRequest.builder()
                .repository(repository)
                .number(nextNumber)
                .title(request.title())
                .description(request.description())
                .author(author)
                .sourceBranch(request.sourceBranch())
                .targetBranch(request.targetBranch())
                .status(PullRequestStatus.OPEN)
                .requiredApprovals(1)
                .build();

        PullRequest saved = pullRequestRepository.save(pullRequest);

        if (files != null) {
            for (PullRequestFileInput input : files) {
                PullRequestFile file = PullRequestFile.builder()
                        .pullRequest(saved)
                        .filePath(input.filePath())
                        .changeType(input.changeType())
                        .oldContent(input.oldContent())
                        .newContent(input.newContent())
                        .build();
                fileRepository.save(file);
            }
        }

        return saved;
    }

    @Transactional(readOnly = true)
    public PullRequest getByRepositoryAndNumber(Long repositoryId, Integer number) {
        return pullRequestRepository.findByRepository_IdAndNumber(repositoryId, number)
                .orElseThrow(() -> new ResourceNotFoundException("Pull request #" + number + " not found"));
    }

    @Transactional(readOnly = true)
    public PullRequest getByIdOrThrow(Long id) {
        return pullRequestRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("PullRequest", id));
    }

    @Transactional(readOnly = true)
    public List<PullRequest> list(Long repositoryId, PullRequestStatus status) {
        if (status != null) {
            return pullRequestRepository.findByRepository_IdAndStatusOrderByCreatedAtDesc(repositoryId, status);
        }
        return pullRequestRepository.findByRepository_IdOrderByCreatedAtDesc(repositoryId);
    }

    @Transactional(readOnly = true)
    public List<FileDiff> getDiffs(Long pullRequestId) {
        List<PullRequestFile> files = fileRepository.findByPullRequest_Id(pullRequestId);

        return files.stream()
                .map(f -> diffServiceClient.computeDiff(new DiffRequest(
                        f.getFilePath(),
                        f.getOldContent(),
                        f.getNewContent(),
                        f.getChangeType().name())))
                .toList();
    }

    /**
     * Merges a pull request after verifying:
     *  1. It is still OPEN
     *  2. It has at least `requiredApprovals` APPROVED reviews and no outstanding CHANGES_REQUESTED
     *  3. All associated checks have completed with SUCCESS
     */
    @Transactional
    public PullRequest merge(Long pullRequestId, Long mergingUserId) {
        PullRequest pr = getByIdOrThrow(pullRequestId);

        if (pr.getStatus() != PullRequestStatus.OPEN) {
            throw new ConflictException("Pull request is not open and cannot be merged");
        }

        repositoryService.assertCanWrite(pr.getRepository().getId(), mergingUserId);

        long approvals = reviewRepository.countByPullRequest_IdAndState(pullRequestId, ReviewState.APPROVED);
        long changesRequested = reviewRepository.countByPullRequest_IdAndState(pullRequestId, ReviewState.CHANGES_REQUESTED);

        if (changesRequested > 0) {
            throw new ConflictException("Cannot merge: outstanding change requests must be resolved first");
        }
        if (approvals < pr.getRequiredApprovals()) {
            throw new ConflictException(
                    "Cannot merge: requires " + pr.getRequiredApprovals() + " approval(s), has " + approvals);
        }

        boolean hasIncompleteChecks = checkRepository.existsByPullRequest_IdAndStatusNot(pullRequestId, CheckStatus.SUCCESS);
        if (hasIncompleteChecks) {
            throw new ConflictException("Cannot merge: all status checks must pass first");
        }

        pr.setStatus(PullRequestStatus.MERGED);
        pr.setMergedAt(Instant.now());

        // In a real Git-backed system this would perform an actual merge commit.
        // Here we advance the target branch head to a synthetic merge SHA to keep
        // the data model consistent without requiring real Git plumbing underneath.
        Branch targetBranch = branchRepository.findByRepository_IdAndName(pr.getRepository().getId(), pr.getTargetBranch())
                .orElseThrow(() -> new ResourceNotFoundException("Target branch not found"));
        targetBranch.setHeadCommitSha(generateSyntheticSha());
        branchRepository.save(targetBranch);

        log.info("Pull request #{} in repository {} merged by user {}",
                pr.getNumber(), pr.getRepository().getId(), mergingUserId);

        return pullRequestRepository.save(pr);
    }

    @Transactional
    public PullRequest close(Long pullRequestId, Long userId) {
        PullRequest pr = getByIdOrThrow(pullRequestId);
        repositoryService.assertCanWrite(pr.getRepository().getId(), userId);

        pr.setStatus(PullRequestStatus.CLOSED);
        pr.setClosedAt(Instant.now());
        return pullRequestRepository.save(pr);
    }

    private String generateSyntheticSha() {
        String combined = (UUID.randomUUID().toString() + UUID.randomUUID().toString())
                .replace("-", "");
        return combined.substring(0, 40);
    }
}
