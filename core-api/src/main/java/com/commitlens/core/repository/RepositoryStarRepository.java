package com.commitlens.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RepositoryStarRepository extends JpaRepository<RepositoryStar, Long> {
    Optional<RepositoryStar> findByRepository_IdAndUser_Id(Long repositoryId, Long userId);
    boolean existsByRepository_IdAndUser_Id(Long repositoryId, Long userId);
}
