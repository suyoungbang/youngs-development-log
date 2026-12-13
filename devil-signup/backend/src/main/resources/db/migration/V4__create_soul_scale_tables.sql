CREATE TABLE soul_scale_games (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    difficulty VARCHAR(10) NOT NULL,
    status     VARCHAR(10) NOT NULL,
    weights    VARCHAR(20) NOT NULL COMMENT '조각 무게. 합은 항상 21. 예: 8,4,6,3',
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id)
);

CREATE TABLE soul_scale_weighings (
    game_id        BIGINT      NOT NULL,
    weighing_order INT         NOT NULL,
    pieces         VARCHAR(20) NOT NULL COMMENT '저울에 올린 조각 번호. 예: 0,1',
    PRIMARY KEY (game_id, weighing_order),
    CONSTRAINT fk_soul_scale_weighings_game FOREIGN KEY (game_id) REFERENCES soul_scale_games (id)
);

CREATE TABLE soul_scale_submissions (
    game_id          BIGINT      NOT NULL,
    submission_order INT         NOT NULL,
    weights          VARCHAR(20) NOT NULL COMMENT '제출한 무게. 예: 8,6,4,3',
    PRIMARY KEY (game_id, submission_order),
    CONSTRAINT fk_soul_scale_submissions_game FOREIGN KEY (game_id) REFERENCES soul_scale_games (id)
);

ALTER TABLE signups
    ADD COLUMN soul_scale_game_id BIGINT NULL COMMENT '영혼 등록을 열어 준 3단계 게임' AFTER formula_game_id,
    ADD CONSTRAINT uk_signups_soul_scale_game UNIQUE (soul_scale_game_id),
    ADD CONSTRAINT fk_signups_soul_scale_game FOREIGN KEY (soul_scale_game_id) REFERENCES soul_scale_games (id);
