package com.commitlens.core.repository;

import com.commitlens.core.branch.Branch;
import com.commitlens.core.branch.BranchRepository;
import com.commitlens.core.common.exception.AccessDeniedException;
import com.commitlens.core.common.exception.ConflictException;
import com.commitlens.core.common.exception.ResourceNotFoundException;
import com.commitlens.core.repository.dto.CreateBranchRequest;
import com.commitlens.core.repository.dto.CreateRepositoryRequest;
import com.commitlens.core.user.User;
import com.commitlens.core.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RepositoryService {

    private final RepositoryRepository repositoryRepository;
    private final RepositoryCollaboratorRepository collaboratorRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final RepositoryStarRepository starRepository;

    @Transactional
    public GitRepository create(Long ownerId, CreateRepositoryRequest request) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> ResourceNotFoundException.of("User", ownerId));

        if (repositoryRepository.existsByOwner_IdAndName(ownerId, request.name())) {
            throw new ConflictException("You already have a repository named '" + request.name() + "'");
        }

        GitRepository repository = GitRepository.builder()
                .owner(owner)
                .name(request.name())
                .description(request.description())
                .visibility(request.visibility())
                .defaultBranch("main")
                .build();

        GitRepository saved = repositoryRepository.save(repository);

        RepositoryCollaborator ownerCollaborator = RepositoryCollaborator.builder()
                .repository(saved)
                .user(owner)
                .role(CollaboratorRole.OWNER)
                .build();
        collaboratorRepository.save(ownerCollaborator);

        Branch defaultBranch = Branch.builder()
                .repository(saved)
                .name("main")
                .headCommitSha(null)
                .build();
        branchRepository.save(defaultBranch);

        return saved;
    }

    @Transactional(readOnly = true)
    public GitRepository getByIdOrThrow(Long id) {
        return repositoryRepository.findByIdWithOwner(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Repository", id));
    }

    @Transactional(readOnly = true)
    public List<GitRepository> listPublicAndOwnedBy(String ownerUsername) {
        if (ownerUsername != null) {
            return repositoryRepository.findByOwner_Username(ownerUsername);
        }
        return repositoryRepository.findByVisibility(RepositoryVisibility.PUBLIC);
    }

    @Transactional(readOnly = true)
    public List<Branch> listBranches(Long repositoryId) {
        getByIdOrThrow(repositoryId);
        return branchRepository.findByRepository_Id(repositoryId);
    }

    @Transactional
    public Branch createBranch(Long repositoryId, Long userId, CreateBranchRequest request) {
        assertCanWrite(repositoryId, userId);
        GitRepository repo = getByIdOrThrow(repositoryId);

        if (branchRepository.findByRepository_IdAndName(repositoryId, request.name()).isPresent()) {
            throw new ConflictException("Branch '" + request.name() + "' already exists");
        }

        String fromSha = null;
        if (request.fromBranch() != null && !request.fromBranch().isBlank()) {
            fromSha = branchRepository.findByRepository_IdAndName(repositoryId, request.fromBranch())
                    .map(Branch::getHeadCommitSha)
                    .orElse(null);
        }

        Branch branch = Branch.builder()
                .repository(repo)
                .name(request.name())
                .headCommitSha(fromSha)
                .build();

        return branchRepository.save(branch);
    }

    @Transactional
    public boolean toggleStar(Long repositoryId, Long userId) {
        GitRepository repo = getByIdOrThrow(repositoryId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ResourceNotFoundException.of("User", userId));

        boolean alreadyStarred = starRepository.existsByRepository_IdAndUser_Id(repositoryId, userId);
        if (alreadyStarred) {
            starRepository.findByRepository_IdAndUser_Id(repositoryId, userId)
                    .ifPresent(starRepository::delete);
            repo.setStarCount(Math.max(0, (repo.getStarCount() != null ? repo.getStarCount() : 1) - 1));
            repositoryRepository.save(repo);
            return false;
        } else {
            RepositoryStar star = RepositoryStar.builder()
                    .repository(repo)
                    .user(user)
                    .build();
            starRepository.save(star);
            repo.setStarCount((repo.getStarCount() != null ? repo.getStarCount() : 0) + 1);
            repositoryRepository.save(repo);
            return true;
        }
    }

    @Transactional(readOnly = true)
    public boolean isStarred(Long repositoryId, Long userId) {
        return starRepository.existsByRepository_IdAndUser_Id(repositoryId, userId);
    }

    @Transactional
    public void addCollaborator(Long repositoryId, Long ownerId, String username, CollaboratorRole role) {
        assertCanWrite(repositoryId, ownerId);
        GitRepository repo = getByIdOrThrow(repositoryId);

        User collaboratorUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User '" + username + "' not found"));

        if (collaboratorRepository.findByRepository_IdAndUser_Id(repositoryId, collaboratorUser.getId()).isPresent()) {
            throw new ConflictException("User '" + username + "' is already a collaborator");
        }

        RepositoryCollaborator collab = RepositoryCollaborator.builder()
                .repository(repo)
                .user(collaboratorUser)
                .role(role)
                .build();
        collaboratorRepository.save(collab);
    }

    @Transactional(readOnly = true)
    public List<RepositoryCollaborator> listCollaborators(Long repositoryId) {
        getByIdOrThrow(repositoryId);
        return collaboratorRepository.findByRepository_Id(repositoryId);
    }

    @Transactional(readOnly = true)
    public void assertCanWrite(Long repositoryId, Long userId) {
        boolean isCollaborator = collaboratorRepository
                .findByRepository_IdAndUser_Id(repositoryId, userId)
                .filter(c -> c.getRole() != CollaboratorRole.VIEWER)
                .isPresent();

        if (!isCollaborator) {
            throw new AccessDeniedException("You do not have write access to this repository");
        }
    }
}
