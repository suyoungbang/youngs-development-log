package com.youngs.devilsignup.boss;

import java.time.LocalDateTime;

import com.youngs.devilsignup.common.GameStateException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 보스 도전 기록. 신청서마다 하나이고, 지금 몇 번째 게임을 어떤 문제로 하는 중인지 저장한다. */
@Entity
@Table(name = "boss_runs")
public class BossRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "signup_id", nullable = false)
    private Long signupId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private BossStage stage;

    @Column(name = "memory_poker_game_id")
    private Long memoryPokerGameId;

    @Column(name = "formula_game_id")
    private Long formulaGameId;

    @Column(name = "soul_scale_game_id")
    private Long soulScaleGameId;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    protected BossRun() {
    }

    public BossRun(Long signupId, LocalDateTime startedAt) {
        this.signupId = signupId;
        this.stage = BossStage.MEMORY_POKER;
        this.startedAt = startedAt;
    }

    /** 지금 단계에서 풀 게임을 정한다. 실패해서 다시 하면 새 게임으로 바뀐다. */
    public void assignGame(Long gameId) {
        switch (stage) {
            case MEMORY_POKER -> memoryPokerGameId = gameId;
            case FORMULA -> formulaGameId = gameId;
            case SOUL_SCALE -> soulScaleGameId = gameId;
        }
    }

    /** 지금 단계에서 푸는 게임 번호. 아직 받지 않았으면 null */
    public Long getCurrentGameId() {
        return switch (stage) {
            case MEMORY_POKER -> memoryPokerGameId;
            case FORMULA -> formulaGameId;
            case SOUL_SCALE -> soulScaleGameId;
        };
    }

    /** 지금 게임을 이겨서 다음 단계로 넘어간다. */
    public void advance() {
        stage = switch (stage) {
            case MEMORY_POKER -> BossStage.FORMULA;
            case FORMULA -> BossStage.SOUL_SCALE;
            case SOUL_SCALE -> throw new GameStateException("보스를 이미 이겼습니다");
        };
    }

    public boolean isLastStage() {
        return stage == BossStage.SOUL_SCALE;
    }

    public Long getId() {
        return id;
    }

    public Long getSignupId() {
        return signupId;
    }

    public BossStage getStage() {
        return stage;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }
}
