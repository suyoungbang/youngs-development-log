CREATE TABLE boss_runs (
    id                   BIGINT      NOT NULL AUTO_INCREMENT,
    signup_id            BIGINT      NOT NULL,
    stage                VARCHAR(12) NOT NULL COMMENT 'MEMORY_POKER, FORMULA, SOUL_SCALE',
    memory_poker_game_id BIGINT      NULL     COMMENT '실패해서 다시 하면 새 게임 번호로 바뀐다',
    formula_game_id      BIGINT      NULL,
    soul_scale_game_id   BIGINT      NULL,
    started_at           DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_boss_runs_signup UNIQUE (signup_id),
    CONSTRAINT fk_boss_runs_signup FOREIGN KEY (signup_id) REFERENCES signups (id),
    CONSTRAINT fk_boss_runs_memory_poker_game FOREIGN KEY (memory_poker_game_id) REFERENCES memory_poker_games (id),
    CONSTRAINT fk_boss_runs_formula_game FOREIGN KEY (formula_game_id) REFERENCES formula_games (id),
    CONSTRAINT fk_boss_runs_soul_scale_game FOREIGN KEY (soul_scale_game_id) REFERENCES soul_scale_games (id)
);

ALTER TABLE signups
    ADD COLUMN completed_at DATETIME(6) NULL COMMENT '보스를 이기고 가입을 완료한 시각' AFTER created_at;
