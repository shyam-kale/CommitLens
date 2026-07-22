package com.commitlens.core.comment;

import com.commitlens.core.comment.dto.CommentResponse;
import com.commitlens.core.user.UserMapper;
import org.springframework.stereotype.Component;

@Component
public class CommentMapper {

    private final UserMapper userMapper;

    public CommentMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public CommentResponse toResponse(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getFilePath(),
                comment.getLineNumber(),
                comment.getThreadId(),
                userMapper.toSummary(comment.getAuthor()),
                comment.getBody(),
                comment.getIsResolved(),
                comment.getCreatedAt()
        );
    }
}
