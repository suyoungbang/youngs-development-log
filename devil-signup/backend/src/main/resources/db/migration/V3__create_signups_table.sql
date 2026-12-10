CREATE TABLE signups (
    id                   BIGINT      NOT NULL AUTO_INCREMENT,
    public_id            CHAR(36)    NOT NULL COMMENT '주소에 쓰는 UUID. 번호를 짐작해 남의 신청서를 고치지 못하게 한다',
    username             VARCHAR(12) NOT NULL,
    password_hash        VARCHAR(60) NULL     COMMENT 'BCrypt',
    status               VARCHAR(12) NOT NULL,
    memory_poker_game_id BIGINT      NOT NULL COMMENT '아이디를 열어 준 1단계 게임',
    formula_game_id      BIGINT      NULL     COMMENT '비밀번호를 열어 준 2단계 게임',
    created_at           DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_signups_public_id UNIQUE (public_id),
    CONSTRAINT uk_signups_username UNIQUE (username),
    CONSTRAINT uk_signups_memory_poker_game UNIQUE (memory_poker_game_id),
    CONSTRAINT uk_signups_formula_game UNIQUE (formula_game_id),
    CONSTRAINT fk_signups_memory_poker_game FOREIGN KEY (memory_poker_game_id) REFERENCES memory_poker_games (id),
    CONSTRAINT fk_signups_formula_game FOREIGN KEY (formula_game_id) REFERENCES formula_games (id)
);
