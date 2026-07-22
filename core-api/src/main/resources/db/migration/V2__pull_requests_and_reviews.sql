-- V2__pull_requests_and_reviews.sql
-- Pull requests, reviews, inline comments, and CI checks

CREATE TABLE pull_requests (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    repository_id   BIGINT NOT NULL,
    number          INT NOT NULL,
    title           VARCHAR(255) NOT NULL,
    description     TEXT,
    author_id       BIGINT NOT NULL,
    source_branch   VARCHAR(255) NOT NULL,
    target_branch   VARCHAR(255) NOT NULL,
    status          VARCHAR(16) NOT NULL DEFAULT 'OPEN',
    required_approvals INT NOT NULL DEFAULT 1,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    merged_at       TIMESTAMP NULL,
    closed_at       TIMESTAMP NULL,
    CONSTRAINT fk_pr_repository FOREIGN KEY (repository_id) REFERENCES repositories(id) ON DELETE CASCADE,
    CONSTRAINT fk_pr_author FOREIGN KEY (author_id) REFERENCES users(id),
    CONSTRAINT uq_pr_repo_number UNIQUE (repository_id, number)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE pull_request_reviewers (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    pull_request_id     BIGINT NOT NULL,
    reviewer_id         BIGINT NOT NULL,
    requested_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_prr_pull_request FOREIGN KEY (pull_request_id) REFERENCES pull_requests(id) ON DELETE CASCADE,
    CONSTRAINT fk_prr_reviewer FOREIGN KEY (reviewer_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uq_prr_pr_reviewer UNIQUE (pull_request_id, reviewer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE reviews (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    pull_request_id BIGINT NOT NULL,
    reviewer_id     BIGINT NOT NULL,
    state           VARCHAR(20) NOT NULL,
    summary         TEXT,
    submitted_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_reviews_pull_request FOREIGN KEY (pull_request_id) REFERENCES pull_requests(id) ON DELETE CASCADE,
    CONSTRAINT fk_reviews_reviewer FOREIGN KEY (reviewer_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE comments (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    pull_request_id BIGINT NOT NULL,
    author_id       BIGINT NOT NULL,
    file_path       VARCHAR(1024),
    line_number     INT,
    thread_id       BIGINT,
    body            TEXT NOT NULL,
    is_resolved     BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_comments_pull_request FOREIGN KEY (pull_request_id) REFERENCES pull_requests(id) ON DELETE CASCADE,
    CONSTRAINT fk_comments_author FOREIGN KEY (author_id) REFERENCES users(id),
    CONSTRAINT fk_comments_thread FOREIGN KEY (thread_id) REFERENCES comments(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE checks (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    pull_request_id BIGINT NOT NULL,
    name            VARCHAR(255) NOT NULL,
    status          VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    details_url     VARCHAR(1024),
    started_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at    TIMESTAMP NULL,
    CONSTRAINT fk_checks_pull_request FOREIGN KEY (pull_request_id) REFERENCES pull_requests(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Snapshot of a file's before/after content for a PR, used by the diff-service
CREATE TABLE pull_request_files (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    pull_request_id     BIGINT NOT NULL,
    file_path           VARCHAR(1024) NOT NULL,
    change_type         VARCHAR(16) NOT NULL DEFAULT 'MODIFIED',
    old_content_blob     LONGTEXT,
    new_content_blob     LONGTEXT,
    CONSTRAINT fk_prf_pull_request FOREIGN KEY (pull_request_id) REFERENCES pull_requests(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_pr_repository ON pull_requests(repository_id);
CREATE INDEX idx_pr_status ON pull_requests(status);
CREATE INDEX idx_reviews_pr ON reviews(pull_request_id);
CREATE INDEX idx_comments_pr ON comments(pull_request_id);
CREATE INDEX idx_checks_pr ON checks(pull_request_id);
CREATE INDEX idx_prf_pr ON pull_request_files(pull_request_id);
