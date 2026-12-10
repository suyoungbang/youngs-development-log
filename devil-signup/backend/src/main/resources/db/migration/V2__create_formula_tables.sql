CREATE TABLE formula_games (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    difficulty VARCHAR(10) NOT NULL,
    status     VARCHAR(10) NOT NULL,
    answer     VARCHAR(10) NOT NULL COMMENT '정답 등식. 예: 3*4=12',
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE formula_guesses (
    game_id     BIGINT      NOT NULL,
    guess_order INT         NOT NULL COMMENT '0부터 시작하는 추측 순서',
    guess       VARCHAR(10) NOT NULL,
    PRIMARY KEY (game_id, guess_order),
    CONSTRAINT fk_formula_guesses_game FOREIGN KEY (game_id) REFERENCES formula_games (id)
);
