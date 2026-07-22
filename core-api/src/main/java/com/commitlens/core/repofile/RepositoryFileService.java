package com.commitlens.core.repofile;

import com.commitlens.core.common.exception.ResourceNotFoundException;
import com.commitlens.core.repofile.dto.FileContentResponse;
import com.commitlens.core.repofile.dto.FileTreeEntry;
import com.commitlens.core.repofile.dto.UpsertFileRequest;
import com.commitlens.core.repository.GitRepository;
import com.commitlens.core.repository.RepositoryService;
import com.commitlens.core.user.User;
import com.commitlens.core.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class RepositoryFileService {

    private final RepositoryFileRepository fileRepository;
    private final RepositoryService repositoryService;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<FileTreeEntry> getTree(Long repositoryId, String branch, String dirPath) {
        repositoryService.getByIdOrThrow(repositoryId);

        List<RepositoryFile> allFiles = fileRepository
                .findByRepository_IdAndBranchOrderByPath(repositoryId, branch);

        // Normalise the requested directory prefix
        String prefix = (dirPath == null || dirPath.isBlank() || dirPath.equals("/")) ? "" : dirPath;
        if (!prefix.isEmpty() && !prefix.endsWith("/")) prefix += "/";

        // Collect direct children (files + virtual directories)
        Set<String> seenDirs = new LinkedHashSet<>();
        List<FileTreeEntry> entries = new ArrayList<>();

        for (RepositoryFile f : allFiles) {
            String path = f.getPath();
            if (!path.startsWith(prefix)) continue;

            String relative = path.substring(prefix.length());
            int slashIdx = relative.indexOf('/');

            if (slashIdx == -1) {
                // Direct file child
                entries.add(new FileTreeEntry(f.getId(), f.getPath(), f.getName(),
                        "file", f.getSize(), f.getCommitMessage(), f.getCommittedAt()));
            } else {
                // Child is inside a sub-directory — emit the dir once
                String dirName = relative.substring(0, slashIdx);
                String dirFullPath = prefix + dirName;
                if (seenDirs.add(dirFullPath)) {
                    entries.add(new FileTreeEntry(null, dirFullPath, dirName,
                            "dir", 0L, null, null));
                }
            }
        }

        // Sort: dirs first, then files alphabetically
        entries.sort(Comparator
                .comparing((FileTreeEntry e) -> e.type().equals("dir") ? 0 : 1)
                .thenComparing(FileTreeEntry::name, String.CASE_INSENSITIVE_ORDER));

        return entries;
    }

    @Transactional(readOnly = true)
    public FileContentResponse getFile(Long repositoryId, String branch, String path) {
        RepositoryFile f = fileRepository
                .findByRepository_IdAndBranchAndPath(repositoryId, branch, path)
                .orElseThrow(() -> new ResourceNotFoundException("File '" + path + "' not found"));

        return toContentResponse(f);
    }

    @Transactional
    public FileContentResponse upsertFile(Long repositoryId, Long userId, UpsertFileRequest req) {
        repositoryService.assertCanWrite(repositoryId, userId);
        GitRepository repo = repositoryService.getByIdOrThrow(repositoryId);
        User committer = userRepository.findById(userId)
                .orElseThrow(() -> ResourceNotFoundException.of("User", userId));

        String branch = (req.branch() != null && !req.branch().isBlank())
                ? req.branch() : repo.getDefaultBranch();
        String path = normalisePath(req.path());
        String name = path.contains("/") ? path.substring(path.lastIndexOf('/') + 1) : path;
        String content = req.content() != null ? req.content() : "";
        long size = content.getBytes(java.nio.charset.StandardCharsets.UTF_8).length;

        Optional<RepositoryFile> existing = fileRepository
                .findByRepository_IdAndBranchAndPath(repositoryId, branch, path);

        RepositoryFile file;
        if (existing.isPresent()) {
            file = existing.get();
            file.setContent(content);
            file.setSize(size);
            file.setCommitMessage(req.commitMessage());
            file.setCommittedBy(committer);
        } else {
            file = RepositoryFile.builder()
                    .repository(repo)
                    .branch(branch)
                    .path(path)
                    .name(name)
                    .content(content)
                    .size(size)
                    .commitMessage(req.commitMessage())
                    .committedBy(committer)
                    .build();
        }

        return toContentResponse(fileRepository.save(file));
    }

    @Transactional
    public void deleteFile(Long repositoryId, Long userId, String branch, String path) {
        repositoryService.assertCanWrite(repositoryId, userId);
        GitRepository repo = repositoryService.getByIdOrThrow(repositoryId);
        String effectiveBranch = (branch != null && !branch.isBlank()) ? branch : repo.getDefaultBranch();
        String normPath = normalisePath(path);

        if (!fileRepository.existsByRepository_IdAndBranchAndPath(repositoryId, effectiveBranch, normPath)) {
            throw new ResourceNotFoundException("File '" + normPath + "' not found");
        }
        fileRepository.deleteByRepository_IdAndBranchAndPath(repositoryId, effectiveBranch, normPath);
    }

    private FileContentResponse toContentResponse(RepositoryFile f) {
        return new FileContentResponse(
                f.getId(), f.getPath(), f.getName(), f.getContent(),
                f.getSize(), f.getBranch(), f.getCommitMessage(),
                f.getCommittedBy() != null ? f.getCommittedBy().getUsername() : null,
                f.getCommittedAt());
    }

    private String normalisePath(String path) {
        return path.replaceAll("^/+", "").replaceAll("/+$", "");
    }
}
