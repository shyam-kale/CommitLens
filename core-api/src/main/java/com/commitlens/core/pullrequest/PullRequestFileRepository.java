package com.commitlens.core.pullrequest;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PullRequestFileRepository extends JpaRepository<PullRequestFile, Long> {
    List<PullRequestFile> findByPullRequest_Id(Long pullRequestId);
}
