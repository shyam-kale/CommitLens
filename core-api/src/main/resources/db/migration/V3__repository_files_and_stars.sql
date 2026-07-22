-- V3__repository_files_and_stars.sql

CREATE TABLE repository_files (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    repository_id   BIGINT NOT NULL,
    branch          VARCHAR(100) NOT NULL DEFAULT 'main',
    path            VARCHAR(500) NOT NULL,
    name            VARCHAR(255) NOT NULL,
    content         LONGTEXT,
    size            BIGINT NOT NULL DEFAULT 0,
    commit_message  VARCHAR(1000),
    committed_by    BIGINT,
    committed_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rf_repository FOREIGN KEY (repository_id) REFERENCES repositories(id) ON DELETE CASCADE,
    CONSTRAINT fk_rf_committer  FOREIGN KEY (committed_by)  REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- prefix-index keeps us well under the 3072-byte InnoDB key limit
-- (8 + 100*4 + 191*4 = 8 + 400 + 764 = 1172 bytes)
CREATE UNIQUE INDEX uq_rf_repo_branch_path
    ON repository_files(repository_id, branch, path(191));

CREATE TABLE repository_stars (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    repository_id   BIGINT NOT NULL,
    user_id         BIGINT NOT NULL,
    starred_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_star_repository FOREIGN KEY (repository_id) REFERENCES repositories(id) ON DELETE CASCADE,
    CONSTRAINT fk_star_user       FOREIGN KEY (user_id)        REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uq_star UNIQUE (repository_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

ALTER TABLE repositories ADD COLUMN star_count INT NOT NULL DEFAULT 0;
ALTER TABLE repositories ADD COLUMN topics     VARCHAR(500);

CREATE INDEX idx_rf_repo_branch ON repository_files(repository_id, branch);
CREATE INDEX idx_stars_repo     ON repository_stars(repository_id);
CREATE INDEX idx_stars_user     ON repository_stars(user_id);
