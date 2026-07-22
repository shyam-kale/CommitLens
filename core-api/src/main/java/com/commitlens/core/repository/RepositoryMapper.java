package com.commitlens.core.repository;

import com.commitlens.core.branch.Branch;
import com.commitlens.core.repository.dto.BranchResponse;
import com.commitlens.core.repository.dto.RepositoryResponse;
import com.commitlens.core.user.UserMapper;
import org.springframework.stereotype.Component;

@Component
public class RepositoryMapper {

    private final UserMapper userMapper;

    public RepositoryMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public RepositoryResponse toResponse(GitRepository repo) {
        return new RepositoryResponse(
                repo.getId(),
                repo.getName(),
                repo.getDescription(),
                repo.getVisibility(),
                repo.getDefaultBranch(),
                userMapper.toSummary(repo.getOwner()),
                repo.getCreatedAt(),
                repo.getStarCount() != null ? repo.getStarCount() : 0,
                repo.getTopics()
        );
    }

    public BranchResponse toResponse(Branch branch) {
        return new BranchResponse(branch.getId(), branch.getName(), branch.getHeadCommitSha());
    }
}
