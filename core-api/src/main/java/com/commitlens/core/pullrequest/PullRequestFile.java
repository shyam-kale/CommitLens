package com.commitlens.core.pullrequest;

import jakarta.persistence.*;
import lombok.*;

/**
 * Stores the before/after content of a single file changed in a pull request.
 * The diff-service consumes this snapshot to produce a rendered, line-level diff.
 */
@Entity
@Table(name = "pull_request_files")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PullRequestFile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pull_request_id", nullable = false)
    private PullRequest pullRequest;

    @Column(name = "file_path", nullable = false, length = 1024)
    private String filePath;

    @Enumerated(EnumType.STRING)
    @Column(name = "change_type", nullable = false, length = 16)
    private FileChangeType changeType;

    @Lob
    @Column(name = "old_content_blob", columnDefinition = "LONGTEXT")
    private String oldContent;

    @Lob
    @Column(name = "new_content_blob", columnDefinition = "LONGTEXT")
    private String newContent;
}
