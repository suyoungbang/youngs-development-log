package com.youngs.devilsignup.memorypoker;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.youngs.devilsignup.common.GameStateException;
import com.youngs.devilsignup.poker.Board;
import com.youngs.devilsignup.poker.Card;
import com.youngs.devilsignup.poker.HandEvaluator;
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

    public static final int MEMORIZE_SECONDS = 20;
    public static final int MAX_ATTEMPTS = 3;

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

    /**
     * 외우는 시간이 끝나면 고르는 단계로 넘어간다. 이미 넘어갔으면 아무것도 바꾸지 않는다.
     * 네트워크가 끊겨 다시 요청해도 같은 공개 카드를 보여주기 위해서다.
     */
    public void reveal(LocalDateTime now) {
        if (status != GameStatus.MEMORIZING) {
            return;
        }
        if (now.isBefore(createdAt.plusSeconds(MEMORIZE_SECONDS))) {
            throw new GameStateException("아직 외우는 시간입니다");
        }
        status = GameStatus.PLAYING;
        revealedAt = now;
    }

    /** 판의 두 위치를 골라 채점한다. 통과하면 PASSED, 기회를 다 쓰면 FAILED가 된다. */
    public MemoryPokerAttempt attempt(int firstPosition, int secondPosition, LocalDateTime now) {
        if (status == GameStatus.MEMORIZING) {
            throw new GameStateException("공개 카드를 먼저 받아야 합니다");
        }
        if (status != GameStatus.PLAYING) {
            throw new GameStateException("이미 끝난 게임입니다");
        }
        HandRank handRank = HandEvaluator.evaluate(getBoard().hand(firstPosition, secondPosition));
        boolean passed = handRank.compareTo(difficulty.target()) >= 0;
        MemoryPokerAttempt attempt = new MemoryPokerAttempt(
                this, attempts.size() + 1, firstPosition, secondPosition, handRank, passed, now);
        attempts.add(attempt);

        if (passed) {
            status = GameStatus.PASSED;
        } else if (attempts.size() == MAX_ATTEMPTS) {
            status = GameStatus.FAILED;
        }
        return attempt;
    }

    public int getRemainingAttempts() {
        return MAX_ATTEMPTS - attempts.size();
    }

    /** 보통 난이도에서 외우는 동안 미리 보여주는 공개 카드. 다른 난이도는 null */
    public Card getPreviewCard() {
        return difficulty.previewsPublicCard() ? publicCards.getFirst() : null;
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
