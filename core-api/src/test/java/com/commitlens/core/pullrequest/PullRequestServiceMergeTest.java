package com.commitlens.core.pullrequest;

import com.commitlens.core.branch.Branch;
import com.commitlens.core.branch.BranchRepository;
import com.commitlens.core.check.CheckRepository;
import com.commitlens.core.check.CheckStatus;
import com.commitlens.core.common.exception.ConflictException;
import com.commitlens.core.diffclient.DiffServiceClient;
import com.commitlens.core.repository.GitRepository;
import com.commitlens.core.repository.RepositoryService;
import com.commitlens.core.review.ReviewRepository;
import com.commitlens.core.review.ReviewState;
import com.commitlens.core.user.User;
import com.commitlens.core.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Verifies the merge-gating business rules: required approvals, outstanding
 * change requests, and passing status checks are all enforced before a
 * pull request is allowed to merge.
 */
@ExtendWith(MockitoExtension.class)
class PullRequestServiceMergeTest {

    @Mock private PullRequestRepository pullRequestRepository;
    @Mock private PullRequestFileRepository fileRepository;
    @Mock private BranchRepository branchRepository;
    @Mock private ReviewRepository reviewRepository;
    @Mock private CheckRepository checkRepository;
    @Mock private UserRepository userRepository;
    @Mock private RepositoryService repositoryService;
    @Mock private DiffServiceClient diffServiceClient;

    @InjectMocks
    private PullRequestService pullRequestService;

    private PullRequest openPullRequest;
    private GitRepository repository;

    @BeforeEach
    void setUp() {
        User author = User.builder().id(1L).username("alice").build();
        repository = GitRepository.builder().id(10L).owner(author).build();

        openPullRequest = PullRequest.builder()
                .id(100L)
                .repository(repository)
                .number(1)
                .author(author)
                .sourceBranch("feature/x")
                .targetBranch("main")
                .status(PullRequestStatus.OPEN)
                .requiredApprovals(1)
                .build();

        when(pullRequestRepository.findById(100L)).thenReturn(Optional.of(openPullRequest));
    }

    @Test
    void mergeSucceedsWhenApprovedAndChecksPass() {
        when(reviewRepository.countByPullRequest_IdAndState(100L, ReviewState.APPROVED)).thenReturn(1L);
        when(reviewRepository.countByPullRequest_IdAndState(100L, ReviewState.CHANGES_REQUESTED)).thenReturn(0L);
        when(checkRepository.existsByPullRequest_IdAndStatusNot(100L, CheckStatus.SUCCESS)).thenReturn(false);
        when(branchRepository.findByRepository_IdAndName(10L, "main"))
                .thenReturn(Optional.of(Branch.builder().id(5L).repository(repository).name("main").build()));
        when(pullRequestRepository.save(any(PullRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PullRequest merged = pullRequestService.merge(100L, 2L);

        assertThat(merged.getStatus()).isEqualTo(PullRequestStatus.MERGED);
        assertThat(merged.getMergedAt()).isNotNull();
        verify(branchRepository).save(any(Branch.class));
    }

    @Test
    void mergeFailsWhenApprovalsInsufficient() {
        when(reviewRepository.countByPullRequest_IdAndState(100L, ReviewState.APPROVED)).thenReturn(0L);
        when(reviewRepository.countByPullRequest_IdAndState(100L, ReviewState.CHANGES_REQUESTED)).thenReturn(0L);

        assertThatThrownBy(() -> pullRequestService.merge(100L, 2L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("requires");

        verify(pullRequestRepository, never()).save(any());
    }

    @Test
    void mergeFailsWhenChangesRequested() {
        when(reviewRepository.countByPullRequest_IdAndState(100L, ReviewState.APPROVED)).thenReturn(2L);
        when(reviewRepository.countByPullRequest_IdAndState(100L, ReviewState.CHANGES_REQUESTED)).thenReturn(1L);

        assertThatThrownBy(() -> pullRequestService.merge(100L, 2L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("change requests");
    }

    @Test
    void mergeFailsWhenChecksIncomplete() {
        when(reviewRepository.countByPullRequest_IdAndState(100L, ReviewState.APPROVED)).thenReturn(1L);
        when(reviewRepository.countByPullRequest_IdAndState(100L, ReviewState.CHANGES_REQUESTED)).thenReturn(0L);
        when(checkRepository.existsByPullRequest_IdAndStatusNot(100L, CheckStatus.SUCCESS)).thenReturn(true);

        assertThatThrownBy(() -> pullRequestService.merge(100L, 2L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("status checks");
    }

    @Test
    void mergeFailsWhenPullRequestAlreadyMerged() {
        openPullRequest.setStatus(PullRequestStatus.MERGED);

        assertThatThrownBy(() -> pullRequestService.merge(100L, 2L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("not open");
    }
}
