package com.commitlens.core.comment;

import com.commitlens.core.comment.dto.CreateCommentRequest;
import com.commitlens.core.common.exception.ResourceNotFoundException;
import com.commitlens.core.pullrequest.PullRequest;
import com.commitlens.core.pullrequest.PullRequestService;
import com.commitlens.core.user.User;
import com.commitlens.core.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PullRequestService pullRequestService;
    private final UserRepository userRepository;

    @Transactional
    public Comment create(Long pullRequestId, Long authorId, CreateCommentRequest request) {
        PullRequest pr = pullRequestService.getByIdOrThrow(pullRequestId);

        User author = userRepository.findById(authorId)
                .orElseThrow(() -> ResourceNotFoundException.of("User", authorId));

        if (request.threadId() != null) {
            commentRepository.findById(request.threadId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent comment thread not found"));
        }

        Comment comment = Comment.builder()
                .pullRequest(pr)
                .author(author)
                .filePath(request.filePath())
                .lineNumber(request.lineNumber())
                .threadId(request.threadId())
                .body(request.body())
                .isResolved(false)
                .build();

        return commentRepository.save(comment);
    }

    @Transactional(readOnly = true)
    public List<Comment> listForPullRequest(Long pullRequestId) {
        return commentRepository.findByPullRequest_IdOrderByCreatedAtAsc(pullRequestId);
    }

    @Transactional
    public Comment resolve(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> ResourceNotFoundException.of("Comment", commentId));
        comment.setIsResolved(true);
        return commentRepository.save(comment);
    }
}
