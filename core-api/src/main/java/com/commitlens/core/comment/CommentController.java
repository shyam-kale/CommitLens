package com.commitlens.core.comment;

import com.commitlens.core.comment.dto.CommentResponse;
import com.commitlens.core.comment.dto.CreateCommentRequest;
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
@RequestMapping("/api/pulls/{pullRequestId}/comments")
@RequiredArgsConstructor
@Tag(name = "Comments", description = "General and inline (line-level) pull request comments")
public class CommentController {

    private final CommentService commentService;
    private final CommentMapper commentMapper;

    @PostMapping
    public ResponseEntity<CommentResponse> create(
            @PathVariable Long pullRequestId,
            @AuthenticationPrincipal AuthenticatedUser principal,
            @Valid @RequestBody CreateCommentRequest request) {

        Comment comment = commentService.create(pullRequestId, principal.id(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(commentMapper.toResponse(comment));
    }

    @GetMapping
    public ResponseEntity<List<CommentResponse>> list(@PathVariable Long pullRequestId) {
        List<CommentResponse> comments = commentService.listForPullRequest(pullRequestId).stream()
                .map(commentMapper::toResponse)
                .toList();
        return ResponseEntity.ok(comments);
    }

    @PatchMapping("/{commentId}/resolve")
    public ResponseEntity<CommentResponse> resolve(
            @PathVariable Long pullRequestId,
            @PathVariable Long commentId) {

        Comment resolved = commentService.resolve(commentId);
        return ResponseEntity.ok(commentMapper.toResponse(resolved));
    }
}
