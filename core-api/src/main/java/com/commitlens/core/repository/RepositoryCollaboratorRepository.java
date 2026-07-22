package com.commitlens.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RepositoryCollaboratorRepository extends JpaRepository<RepositoryCollaborator, Long> {
    Optional<RepositoryCollaborator> findByRepository_IdAndUser_Id(Long repositoryId, Long userId);

    @Query("SELECT c FROM RepositoryCollaborator c JOIN FETCH c.user WHERE c.repository.id = :repoId")
    List<RepositoryCollaborator> findByRepository_Id(@Param("repoId") Long repositoryId);
}
