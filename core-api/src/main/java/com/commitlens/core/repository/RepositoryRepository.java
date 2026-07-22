package com.commitlens.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RepositoryRepository extends JpaRepository<GitRepository, Long> {

    @Query("SELECT r FROM GitRepository r JOIN FETCH r.owner WHERE r.id = :id")
    Optional<GitRepository> findByIdWithOwner(@Param("id") Long id);

    @Query("SELECT r FROM GitRepository r JOIN FETCH r.owner WHERE r.owner.username = :username AND r.name = :name")
    Optional<GitRepository> findByOwner_UsernameAndName(@Param("username") String ownerUsername, @Param("name") String name);

    @Query("SELECT r FROM GitRepository r JOIN FETCH r.owner WHERE r.owner.username = :username")
    List<GitRepository> findByOwner_Username(@Param("username") String ownerUsername);

    @Query("SELECT r FROM GitRepository r JOIN FETCH r.owner WHERE r.visibility = :visibility")
    List<GitRepository> findByVisibility(@Param("visibility") RepositoryVisibility visibility);

    boolean existsByOwner_IdAndName(Long ownerId, String name);
}
