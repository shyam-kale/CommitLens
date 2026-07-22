package com.commitlens.core.repository;

import com.commitlens.core.repository.dto.*;
import com.commitlens.core.security.AuthenticatedUser;
import com.commitlens.core.user.UserMapper;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/repositories")
@RequiredArgsConstructor
@Tag(name = "Repositories", description = "Create and browse repositories")
public class RepositoryController {

    private final RepositoryService repositoryService;
    private final RepositoryMapper repositoryMapper;
    private final UserMapper userMapper;

    @PostMapping
    public ResponseEntity<RepositoryResponse> create(
            @AuthenticationPrincipal AuthenticatedUser principal,
            @Valid @RequestBody CreateRepositoryRequest request) {
        GitRepository repository = repositoryService.create(principal.id(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(repositoryMapper.toResponse(repository));
    }

    @GetMapping
    public ResponseEntity<List<RepositoryResponse>> list(@RequestParam(required = false) String owner) {
        List<RepositoryResponse> repositories = repositoryService.listPublicAndOwnedBy(owner).stream()
                .map(repositoryMapper::toResponse)
                .toList();
        return ResponseEntity.ok(repositories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RepositoryResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(repositoryMapper.toResponse(repositoryService.getByIdOrThrow(id)));
    }

    // ── Branches ────────────────────────────────────────────────────────────

    @GetMapping("/{id}/branches")
    public ResponseEntity<List<BranchResponse>> listBranches(@PathVariable Long id) {
        List<BranchResponse> branches = repositoryService.listBranches(id).stream()
                .map(repositoryMapper::toResponse)
                .toList();
        return ResponseEntity.ok(branches);
    }

    @PostMapping("/{id}/branches")
    public ResponseEntity<BranchResponse> createBranch(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser principal,
            @Valid @RequestBody CreateBranchRequest request) {
        var branch = repositoryService.createBranch(id, principal.id(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(repositoryMapper.toResponse(branch));
    }

    // ── Stars ────────────────────────────────────────────────────────────────

    @PostMapping("/{id}/star")
    public ResponseEntity<Map<String, Object>> toggleStar(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser principal) {
        boolean starred = repositoryService.toggleStar(id, principal.id());
        return ResponseEntity.ok(Map.of("starred", starred));
    }

    @GetMapping("/{id}/star")
    public ResponseEntity<Map<String, Object>> getStarStatus(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser principal) {
        boolean starred = repositoryService.isStarred(id, principal.id());
        return ResponseEntity.ok(Map.of("starred", starred));
    }

    // ── Collaborators ────────────────────────────────────────────────────────

    @GetMapping("/{id}/collaborators")
    public ResponseEntity<List<CollaboratorResponse>> listCollaborators(@PathVariable Long id) {
        List<CollaboratorResponse> collabs = repositoryService.listCollaborators(id).stream()
                .map(c -> new CollaboratorResponse(c.getId(), userMapper.toSummary(c.getUser()), c.getRole()))
                .toList();
        return ResponseEntity.ok(collabs);
    }

    @PostMapping("/{id}/collaborators")
    public ResponseEntity<Void> addCollaborator(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser principal,
            @Valid @RequestBody AddCollaboratorRequest request) {
        CollaboratorRole role = request.role() != null ? request.role() : CollaboratorRole.CONTRIBUTOR;
        repositoryService.addCollaborator(id, principal.id(), request.username(), role);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
