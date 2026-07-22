package com.commitlens.core.check;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CheckRepository extends JpaRepository<Check, Long> {

    List<Check> findByPullRequest_Id(Long pullRequestId);

    boolean existsByPullRequest_IdAndStatusNot(Long pullRequestId, CheckStatus status);
}
