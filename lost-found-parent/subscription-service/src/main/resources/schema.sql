CREATE TABLE IF NOT EXISTS subscription (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    keyword VARCHAR(128),
    location VARCHAR(128),
    category VARCHAR(64),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS subscription_match_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    subscription_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    clue_id BIGINT NOT NULL,
    clue_title VARCHAR(128) NOT NULL,
    clue_type VARCHAR(32) NOT NULL,
    category VARCHAR(64),
    location VARCHAR(128),
    matched_fields VARCHAR(128) NOT NULL,
    notification_created TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_subscription_match UNIQUE (subscription_id, clue_id),
    CONSTRAINT fk_subscription_match_subscription FOREIGN KEY (subscription_id) REFERENCES subscription (id)
);
