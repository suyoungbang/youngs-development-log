-- 보스를 "세 게임 연속"에서 새 게임 하나(영혼 21g 계약)로 바꾸면서 진행 순서를 저장하던 테이블은 필요 없어졌다.
DROP TABLE boss_runs;

CREATE TABLE boss_games (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    signup_id  BIGINT      NOT NULL COMMENT '지면 새 게임으로 다시 하므로 신청서 하나에 여러 게임이 있을 수 있다',
    status     VARCHAR(10) NOT NULL,
    cards      VARCHAR(20) NOT NULL COMMENT '1~9를 섞은 카드 9장. 예: 9,8,4,1,2,3,5,6,7',
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_boss_games_signup FOREIGN KEY (signup_id) REFERENCES signups (id)
);

CREATE TABLE boss_attempts (
    game_id       BIGINT      NOT NULL,
    attempt_order INT         NOT NULL,
    positions     VARCHAR(10) NOT NULL COMMENT '고른 카드 위치. 예: 0,1,2',
    PRIMARY KEY (game_id, attempt_order),
    CONSTRAINT fk_boss_attempts_game FOREIGN KEY (game_id) REFERENCES boss_games (id)
);
