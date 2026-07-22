package com.commitlens.core.pullrequest;

import com.commitlens.core.pullrequest.dto.PullRequestResponse;
import com.commitlens.core.user.UserMapper;
import org.springframework.stereotype.Component;

@Component
public class PullRequestMapper {

    private final UserMapper userMapper;

    public PullRequestMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public PullRequestResponse toResponse(PullRequest pr) {
        return new PullRequestResponse(
                pr.getId(),
                pr.getNumber(),
                pr.getTitle(),
                pr.getDescription(),
                userMapper.toSummary(pr.getAuthor()),
                pr.getSourceBranch(),
                pr.getTargetBranch(),
                pr.getStatus(),
                pr.getRequiredApprovals(),
                pr.getCreatedAt(),
                pr.getUpdatedAt(),
                pr.getMergedAt()
        );
    }
}
