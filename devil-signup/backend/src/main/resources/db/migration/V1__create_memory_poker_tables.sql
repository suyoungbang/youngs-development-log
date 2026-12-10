CREATE TABLE memory_poker_games (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    difficulty   VARCHAR(10) NOT NULL,
    status       VARCHAR(10) NOT NULL,
    board_cards  VARCHAR(64) NOT NULL COMMENT '카드 16장. 예: AS,10H,QD',
    public_cards VARCHAR(16) NOT NULL COMMENT '공개 카드 3장',
    created_at   DATETIME(6) NOT NULL,
    revealed_at  DATETIME(6) NULL,
    PRIMARY KEY (id)
);

CREATE TABLE memory_poker_attempts (
    id              BIGINT      NOT NULL AUTO_INCREMENT,
    game_id         BIGINT      NOT NULL,
    attempt_number  INT         NOT NULL COMMENT '1~3',
    first_position  INT         NOT NULL COMMENT '0~15',
    second_position INT         NOT NULL COMMENT '0~15',
    hand_rank       VARCHAR(20) NOT NULL,
    passed          BOOLEAN     NOT NULL,
    created_at      DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_memory_poker_attempts_game FOREIGN KEY (game_id) REFERENCES memory_poker_games (id),
    CONSTRAINT uk_memory_poker_attempts_game_number UNIQUE (game_id, attempt_number)
);
