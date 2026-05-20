CREATE TABLE IF NOT EXISTS sensitive_word (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    word VARCHAR(128) NOT NULL,
    enabled TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_sensitive_word UNIQUE (word)
);

CREATE TABLE IF NOT EXISTS audit_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    clue_id BIGINT NOT NULL,
    submitter_user_id BIGINT NOT NULL,
    title VARCHAR(128) NOT NULL,
    clue_type VARCHAR(32) NOT NULL,
    category VARCHAR(64) NOT NULL,
    location VARCHAR(128) NOT NULL,
    description TEXT NOT NULL,
    tags VARCHAR(255),
    current_status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    audit_status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    audit_reason VARCHAR(255),
    auditor_user_id BIGINT,
    sensitive_hit_words VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    audited_at DATETIME NULL,
    CONSTRAINT uk_audit_record_clue UNIQUE (clue_id)
);

INSERT IGNORE INTO sensitive_word (word, enabled) VALUES
('诈骗', 1),
('外挂', 1),
('代考', 1),
('违禁品', 1);
