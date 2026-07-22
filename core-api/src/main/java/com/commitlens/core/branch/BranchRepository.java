package com.commitlens.core.branch;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BranchRepository extends JpaRepository<Branch, Long> {

    List<Branch> findByRepository_Id(Long repositoryId);

    Optional<Branch> findByRepository_IdAndName(Long repositoryId, String name);
}
