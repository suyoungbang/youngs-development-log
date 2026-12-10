package com.youngs.devilsignup.formula;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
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

/** 수식 신호등 한 판. 정답 등식과 지금까지의 추측을 저장한다. */
@Entity
@Table(name = "formula_games")
public class FormulaGame {

    public static final int MAX_GUESSES = 6;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private FormulaDifficulty difficulty;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private FormulaStatus status;

    @Column(nullable = false, length = 10)
    private String answer;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** 추측은 문자열 하나라서 엔티티 대신 값 목록으로 저장한다. 색은 정답과 비교해 다시 계산할 수 있다. */
    @ElementCollection
    @CollectionTable(name = "formula_guesses", joinColumns = @JoinColumn(name = "game_id"))
    @OrderColumn(name = "guess_order")
    @Column(name = "guess", nullable = false, length = 10)
    private List<String> guesses = new ArrayList<>();

    protected FormulaGame() {
    }

    public FormulaGame(FormulaDifficulty difficulty, Equation answer, LocalDateTime createdAt) {
        this.difficulty = difficulty;
        this.status = FormulaStatus.PLAYING;
        this.answer = answer.text();
        this.createdAt = createdAt;
    }

    /** 참인 등식을 추측한다. 틀린 등식이나 칸 수가 다른 입력은 기회를 쓰지 않고 예외를 던진다. */
    public FormulaGuess guess(String text) {
        if (status != FormulaStatus.PLAYING) {
            throw new GameStateException("이미 끝난 게임입니다");
        }
        if (text == null || text.length() != answer.length()) {
            throw new InvalidEquationException(answer.length() + "칸을 모두 채워야 합니다");
        }
        Equation.parse(text);

        guesses.add(text);
        if (text.equals(answer)) {
            status = FormulaStatus.PASSED;
        } else if (guesses.size() == MAX_GUESSES) {
            status = FormulaStatus.FAILED;
        }
        return new FormulaGuess(guesses.size(), text, SignalJudge.judge(answer, text));
    }

    public int getRemainingGuesses() {
        return MAX_GUESSES - guesses.size();
    }

    /** 게임이 끝난 뒤에만 정답을 알려준다. 진행 중이면 null */
    public String getRevealedAnswer() {
        return status == FormulaStatus.PLAYING ? null : answer;
    }

    public Long getId() {
        return id;
    }

    public FormulaDifficulty getDifficulty() {
        return difficulty;
    }

    public FormulaStatus getStatus() {
        return status;
    }

    public String getAnswer() {
        return answer;
    }

    public int getLength() {
        return answer.length();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<String> getGuesses() {
        return Collections.unmodifiableList(guesses);
    }
}
