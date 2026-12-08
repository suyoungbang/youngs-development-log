package com.youngs.devilsignup.memorypoker;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.youngs.devilsignup.poker.Board;
import com.youngs.devilsignup.poker.Card;
import com.youngs.devilsignup.poker.HandRank;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/** 메모리 포커 한 판. 서버가 나눠준 판과 진행 상태, 시도 기록을 저장한다. */
@Entity
@Table(name = "memory_poker_games")
public class MemoryPokerGame {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Difficulty difficulty;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private GameStatus status;

    @Convert(converter = CardListConverter.class)
    @Column(name = "board_cards", nullable = false, length = 64)
    private List<Card> boardCards;

    @Convert(converter = CardListConverter.class)
    @Column(name = "public_cards", nullable = false, length = 16)
    private List<Card> publicCards;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "revealed_at")
    private LocalDateTime revealedAt;

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("attemptNumber")
    private List<MemoryPokerAttempt> attempts = new ArrayList<>();

    /** JPA가 DB에서 읽어 올 때 쓰는 생성자 */
    protected MemoryPokerGame() {
    }

    public MemoryPokerGame(Difficulty difficulty, Board board, LocalDateTime createdAt) {
        this.difficulty = difficulty;
        this.status = GameStatus.MEMORIZING;
        this.boardCards = board.cards();
        this.publicCards = board.publicCards();
        this.createdAt = createdAt;
    }

    public void addAttempt(int firstPosition, int secondPosition, HandRank handRank, boolean passed,
            LocalDateTime createdAt) {
        attempts.add(new MemoryPokerAttempt(
                this, attempts.size() + 1, firstPosition, secondPosition, handRank, passed, createdAt));
    }

    public Long getId() {
        return id;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public GameStatus getStatus() {
        return status;
    }

    public Board getBoard() {
        return new Board(boardCards, publicCards);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getRevealedAt() {
        return revealedAt;
    }

    public List<MemoryPokerAttempt> getAttempts() {
        return Collections.unmodifiableList(attempts);
    }
}
