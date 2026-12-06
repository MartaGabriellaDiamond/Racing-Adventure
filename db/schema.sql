CREATE DATABASE IF NOT EXISTS racing_adventure;
USE racing_adventure;

CREATE TABLE IF NOT EXISTS players (
    id INT AUTO_INCREMENT PRIMARY KEY,
    player_name VARCHAR(80) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS scores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    player_id INT NOT NULL,
    score INT NOT NULL,
    coins INT NOT NULL,
    level_reached TINYINT NOT NULL,
    played_at DATETIME NOT NULL,
    CONSTRAINT fk_scores_player FOREIGN KEY (player_id) REFERENCES players(id),
    CONSTRAINT chk_score_nonnegative CHECK (score >= 0),
    CONSTRAINT chk_level_range CHECK (level_reached BETWEEN 1 AND 5)
);

INSERT INTO players(player_name) VALUES ('Pemain Contoh')
ON DUPLICATE KEY UPDATE player_name = VALUES(player_name);
