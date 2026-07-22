package com.commitlens.core.repofile;

import com.commitlens.core.repository.GitRepository;
import com.commitlens.core.user.User;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "repository_files")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class RepositoryFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "repository_id", nullable = false)
    private GitRepository repository;

    @Column(nullable = false, length = 100)
    private String branch;

    /** Full path from repo root, e.g. "src/main/App.java" */
    @Column(nullable = false, length = 1024)
    private String path;

    /** Filename only, e.g. "App.java" */
    @Column(nullable = false, length = 255)
    private String name;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String content;

    @Column(nullable = false)
    private Long size;

    @Column(name = "commit_message", length = 1000)
    private String commitMessage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "committed_by")
    private User committedBy;

    @CreationTimestamp
    @Column(name = "committed_at", updatable = false)
    private Instant committedAt;
}
