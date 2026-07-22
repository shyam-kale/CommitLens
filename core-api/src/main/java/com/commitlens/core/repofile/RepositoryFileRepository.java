package com.commitlens.core.repofile;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RepositoryFileRepository extends JpaRepository<RepositoryFile, Long> {

    /** All files in a branch (for the file tree) */
    List<RepositoryFile> findByRepository_IdAndBranchOrderByPath(Long repositoryId, String branch);

    /** Files directly under a specific directory prefix */
    @Query("SELECT f FROM RepositoryFile f WHERE f.repository.id = :repoId AND f.branch = :branch " +
           "AND f.path LIKE CONCAT(:prefix, '%') ORDER BY f.path")
    List<RepositoryFile> findByRepoAndBranchWithPrefix(
            @Param("repoId") Long repoId,
            @Param("branch") String branch,
            @Param("prefix") String prefix);

    Optional<RepositoryFile> findByRepository_IdAndBranchAndPath(Long repositoryId, String branch, String path);

    boolean existsByRepository_IdAndBranchAndPath(Long repositoryId, String branch, String path);

    void deleteByRepository_IdAndBranchAndPath(Long repositoryId, String branch, String path);

    int countByRepository_IdAndBranch(Long repositoryId, String branch);
}
