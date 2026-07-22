package com.commitlens.core.repofile;

import com.commitlens.core.repofile.dto.FileContentResponse;
import com.commitlens.core.repofile.dto.FileTreeEntry;
import com.commitlens.core.repofile.dto.UpsertFileRequest;
import com.commitlens.core.security.AuthenticatedUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/repositories/{repositoryId}/files")
@RequiredArgsConstructor
@Tag(name = "Repository Files", description = "Browse and manage repository file tree")
public class RepositoryFileController {

    private final RepositoryFileService fileService;

    /** List directory contents: GET /api/repositories/{id}/files?branch=main&path=src */
    @GetMapping
    public ResponseEntity<List<FileTreeEntry>> listTree(
            @PathVariable Long repositoryId,
            @RequestParam(defaultValue = "main") String branch,
            @RequestParam(required = false) String path) {

        return ResponseEntity.ok(fileService.getTree(repositoryId, branch, path));
    }

    /** Get file content: GET /api/repositories/{id}/files/content?branch=main&path=src/App.java */
    @GetMapping("/content")
    public ResponseEntity<FileContentResponse> getFile(
            @PathVariable Long repositoryId,
            @RequestParam(defaultValue = "main") String branch,
            @RequestParam String path) {

        return ResponseEntity.ok(fileService.getFile(repositoryId, branch, path));
    }

    /** Create or update a file */
    @PutMapping
    public ResponseEntity<FileContentResponse> upsertFile(
            @PathVariable Long repositoryId,
            @AuthenticationPrincipal AuthenticatedUser principal,
            @Valid @RequestBody UpsertFileRequest request) {

        FileContentResponse response = fileService.upsertFile(repositoryId, principal.id(), request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /** Delete a file */
    @DeleteMapping
    public ResponseEntity<Void> deleteFile(
            @PathVariable Long repositoryId,
            @AuthenticationPrincipal AuthenticatedUser principal,
            @RequestParam(defaultValue = "main") String branch,
            @RequestParam String path) {

        fileService.deleteFile(repositoryId, principal.id(), branch, path);
        return ResponseEntity.noContent().build();
    }
}
