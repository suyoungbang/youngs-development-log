package com.youngs.devilsignup.memorypoker;

import java.time.LocalDateTime;

import com.youngs.devilsignup.poker.HandRank;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** 판에서 2장을 골라 본 시도 한 번. 한 게임에 최대 3번. */
@Entity
@Table(name = "memory_poker_attempts")
public class MemoryPokerAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private MemoryPokerGame game;

    @Column(name = "attempt_number", nullable = false)
    private int attemptNumber;

    @Column(name = "first_position", nullable = false)
    private int firstPosition;

    @Column(name = "second_position", nullable = false)
    private int secondPosition;

    @Enumerated(EnumType.STRING)
    @Column(name = "hand_rank", nullable = false, length = 20)
    private HandRank handRank;

    @Column(nullable = false)
    private boolean passed;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** JPA가 DB에서 읽어 올 때 쓰는 생성자 */
    protected MemoryPokerAttempt() {
    }

    MemoryPokerAttempt(MemoryPokerGame game, int attemptNumber, int firstPosition, int secondPosition,
            HandRank handRank, boolean passed, LocalDateTime createdAt) {
        this.game = game;
        this.attemptNumber = attemptNumber;
        this.firstPosition = firstPosition;
        this.secondPosition = secondPosition;
        this.handRank = handRank;
        this.passed = passed;
        this.createdAt = createdAt;
    }

    MemoryPokerGame getGame() {
        return game;
    }

    public int getAttemptNumber() {
        return attemptNumber;
    }

    public int getFirstPosition() {
        return firstPosition;
    }

    public int getSecondPosition() {
        return secondPosition;
    }

    public HandRank getHandRank() {
        return handRank;
    }

    public boolean isPassed() {
        return passed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
