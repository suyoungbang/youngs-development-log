package com.youngs.devilsignup.boss;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import com.youngs.devilsignup.common.GameStateException;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

/**
 * 보스 "영혼 21g 계약" 한 판. 앞의 세 게임을 하나로 합쳤다.
 * 카드를 외우고(메모리 포커), □+□+□=21을 완성하고(수식 신호등), 틀리면 합만 알려준다(영혼 저울).
 */
@Entity
@Table(name = "boss_games")
public class BossGame {

    public static final int CARD_COUNT = 9;
    public static final int PICK_COUNT = 3;
    public static final int TARGET = 21;
    public static final int MAX_ATTEMPTS = 3;
    public static final int MEMORIZE_SECONDS = 10;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "signup_id", nullable = false)
    private Long signupId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private BossStatus status;

    /** 섞인 카드. 예: "9,8,4,1,2,3,5,6,7" */
    @Column(nullable = false, length = 20)
    private String cards;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** 고른 카드 위치. 예: "0,1,2". 합은 카드로 다시 계산할 수 있어서 저장하지 않는다. */
    @ElementCollection
    @CollectionTable(name = "boss_attempts", joinColumns = @JoinColumn(name = "game_id"))
    @OrderColumn(name = "attempt_order")
    @Column(name = "positions", nullable = false, length = 10)
    private List<String> attempts = new ArrayList<>();

    protected BossGame() {
    }

    public BossGame(Long signupId, List<Integer> cards, LocalDateTime createdAt) {
        this.signupId = signupId;
        this.status = BossStatus.PLAYING;
        this.cards = join(cards);
        this.createdAt = createdAt;
    }

    /** 카드 3장을 골라 합이 21인지 확인한다. 잘못 고르면 기회를 쓰지 않고 예외를 던진다. */
    public BossAttempt attempt(List<Integer> positions, LocalDateTime now) {
        if (status != BossStatus.PLAYING) {
            throw new GameStateException("이미 끝난 게임입니다");
        }
        if (now.isBefore(createdAt.plusSeconds(MEMORIZE_SECONDS))) {
            throw new GameStateException("아직 외우는 시간입니다");
        }
        if (positions.size() != PICK_COUNT) {
            throw new IllegalArgumentException("카드를 " + PICK_COUNT + "장 골라야 합니다");
        }
        if (new HashSet<>(positions).size() != PICK_COUNT) {
            throw new IllegalArgumentException("같은 카드를 두 번 고를 수 없습니다");
        }
        if (positions.stream().anyMatch(p -> p < 0 || p >= CARD_COUNT)) {
            throw new IllegalArgumentException("없는 카드입니다");
        }

        attempts.add(join(positions));
        List<Integer> board = getCards();
        int sum = positions.stream().mapToInt(board::get).sum();
        if (sum == TARGET) {
            status = BossStatus.PASSED;
        } else if (attempts.size() == MAX_ATTEMPTS) {
            status = BossStatus.FAILED;
        }
        return new BossAttempt(attempts.size(), sum);
    }

    public int getRemainingAttempts() {
        return MAX_ATTEMPTS - attempts.size();
    }

    public Long getId() {
        return id;
    }

    public Long getSignupId() {
        return signupId;
    }

    public BossStatus getStatus() {
        return status;
    }

    public List<Integer> getCards() {
        return Arrays.stream(cards.split(",")).map(Integer::valueOf).toList();
    }

    private static String join(List<Integer> numbers) {
        return String.join(",", numbers.stream().map(String::valueOf).toList());
    }
}
