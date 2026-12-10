package com.youngs.devilsignup.soulscale;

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

/** 저울 게임 한 판. 영혼 조각의 무게와 저울·제출 기록을 저장한다. */
@Entity
@Table(name = "soul_scale_games")
public class SoulScaleGame {

    public static final int TOTAL_WEIGHT = 21;
    public static final int MAX_SUBMISSIONS = 2;
    public static final int MIN_WEIGHT = 1;
    public static final int MAX_WEIGHT = 9;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private SoulDifficulty difficulty;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private SoulScaleStatus status;

    /** 조각 무게. 예: "8,4,6,3" */
    @Column(nullable = false, length = 20)
    private String weights;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** 저울에 올린 조각 번호. 예: "0,1". 합은 무게로 다시 계산할 수 있어서 저장하지 않는다. */
    @ElementCollection
    @CollectionTable(name = "soul_scale_weighings", joinColumns = @JoinColumn(name = "game_id"))
    @OrderColumn(name = "weighing_order")
    @Column(name = "pieces", nullable = false, length = 20)
    private List<String> weighings = new ArrayList<>();

    /** 제출한 무게. 예: "8,6,4,3" */
    @ElementCollection
    @CollectionTable(name = "soul_scale_submissions", joinColumns = @JoinColumn(name = "game_id"))
    @OrderColumn(name = "submission_order")
    @Column(name = "weights", nullable = false, length = 20)
    private List<String> submissions = new ArrayList<>();

    protected SoulScaleGame() {
    }

    public SoulScaleGame(SoulDifficulty difficulty, List<Integer> weights, LocalDateTime createdAt) {
        this.difficulty = difficulty;
        this.status = SoulScaleStatus.PLAYING;
        this.weights = join(weights);
        this.createdAt = createdAt;
    }

    /** 고른 조각들을 저울에 올려 무게 합을 잰다. 잘못 올리면 횟수를 쓰지 않고 예외를 던진다. */
    public SoulWeighing weigh(List<Integer> pieces) {
        checkPlaying();
        if (getRemainingWeighings() == 0) {
            throw new GameStateException("저울을 더 쓸 수 없습니다");
        }
        if (pieces.stream().anyMatch(p -> p < 0 || p >= getPieceCount())) {
            throw new IllegalArgumentException("없는 조각입니다");
        }
        if (new HashSet<>(pieces).size() != pieces.size()) {
            throw new IllegalArgumentException("같은 조각을 두 번 올릴 수 없습니다");
        }
        if (pieces.size() < difficulty.minPiecesOnScale()) {
            throw new IllegalArgumentException("저울에 조각을 " + difficulty.minPiecesOnScale() + "개 이상 올려야 합니다");
        }
        weighings.add(join(pieces));
        List<Integer> answer = getWeights();
        int total = pieces.stream().mapToInt(answer::get).sum();
        return new SoulWeighing(weighings.size(), List.copyOf(pieces), total);
    }

    /** 조각마다 무게를 제출한다. 형식이 틀리거나 합이 21g이 아니면 기회를 쓰지 않는다. */
    public SoulSubmission submit(List<Integer> guess) {
        checkPlaying();
        if (guess.size() != getPieceCount()) {
            throw new IllegalArgumentException("조각 " + getPieceCount() + "개의 무게를 모두 입력해야 합니다");
        }
        if (guess.stream().anyMatch(w -> w < MIN_WEIGHT || w > MAX_WEIGHT)) {
            throw new IllegalArgumentException("무게는 " + MIN_WEIGHT + "~" + MAX_WEIGHT + "g입니다");
        }
        int sum = guess.stream().mapToInt(Integer::intValue).sum();
        if (sum != TOTAL_WEIGHT) {
            throw new IllegalArgumentException("무게의 합이 " + TOTAL_WEIGHT + "g이 아닙니다. 지금 합은 " + sum + "g입니다");
        }

        submissions.add(join(guess));
        List<Integer> answer = getWeights();
        List<Boolean> correct = new ArrayList<>();
        for (int i = 0; i < answer.size(); i++) {
            correct.add(answer.get(i).equals(guess.get(i)));
        }
        if (!correct.contains(false)) {
            status = SoulScaleStatus.PASSED;
        } else if (submissions.size() == MAX_SUBMISSIONS) {
            status = SoulScaleStatus.FAILED;
        }
        return new SoulSubmission(submissions.size(), List.copyOf(correct));
    }

    public int getRemainingWeighings() {
        return difficulty.maxWeighings() - weighings.size();
    }

    public int getRemainingSubmissions() {
        return MAX_SUBMISSIONS - submissions.size();
    }

    /** 게임이 끝난 뒤에만 정답을 알려준다. 진행 중이면 null */
    public List<Integer> getRevealedWeights() {
        return status == SoulScaleStatus.PLAYING ? null : getWeights();
    }

    private void checkPlaying() {
        if (status != SoulScaleStatus.PLAYING) {
            throw new GameStateException("이미 끝난 게임입니다");
        }
    }

    public int getPieceCount() {
        return difficulty.pieces();
    }

    public Long getId() {
        return id;
    }

    public SoulDifficulty getDifficulty() {
        return difficulty;
    }

    public SoulScaleStatus getStatus() {
        return status;
    }

    public List<Integer> getWeights() {
        return split(weights);
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    private static String join(List<Integer> numbers) {
        return String.join(",", numbers.stream().map(String::valueOf).toList());
    }

    private static List<Integer> split(String text) {
        return Arrays.stream(text.split(",")).map(Integer::valueOf).toList();
    }
}
