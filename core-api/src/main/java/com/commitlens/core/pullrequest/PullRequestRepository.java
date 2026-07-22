package com.commitlens.core.pullrequest;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PullRequestRepository extends JpaRepository<PullRequest, Long> {

    List<PullRequest> findByRepository_IdAndStatusOrderByCreatedAtDesc(Long repositoryId, PullRequestStatus status);

    List<PullRequest> findByRepository_IdOrderByCreatedAtDesc(Long repositoryId);

    Optional<PullRequest> findByRepository_IdAndNumber(Long repositoryId, Integer number);

    @Query("SELECT COALESCE(MAX(pr.number), 0) FROM PullRequest pr WHERE pr.repository.id = :repositoryId")
    Integer findMaxNumberForRepository(@Param("repositoryId") Long repositoryId);
}
