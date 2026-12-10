package com.youngs.devilsignup.formula;

import static com.youngs.devilsignup.formula.Signal.GREEN;
import static com.youngs.devilsignup.formula.Signal.YELLOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.youngs.devilsignup.common.GameStateException;

class FormulaGameTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 10, 12, 0);

    private final FormulaGame game = new FormulaGame(FormulaDifficulty.NORMAL, Equation.parse("3*4=12"), NOW);

    @Test
    void 처음에는_진행_중이고_기회가_6번이다() {
        assertThat(game.getStatus()).isEqualTo(FormulaStatus.PLAYING);
        assertThat(game.getRemainingGuesses()).isEqualTo(6);
        assertThat(game.getLength()).isEqualTo(6);
    }

    @Test
    void 틀리면_칸마다_색을_알려주고_기회가_줄어든다() {
        FormulaGuess guess = game.guess("4*3=12");

        assertThat(guess.guessNumber()).isEqualTo(1);
        assertThat(guess.signals()).containsExactly(YELLOW, GREEN, YELLOW, GREEN, GREEN, GREEN);
        assertThat(game.getStatus()).isEqualTo(FormulaStatus.PLAYING);
        assertThat(game.getRemainingGuesses()).isEqualTo(5);
    }

    @Test
    void 정답과_글자가_똑같으면_통과한다() {
        game.guess("4*3=12");
        FormulaGuess guess = game.guess("3*4=12");

        assertThat(guess.guessNumber()).isEqualTo(2);
        assertThat(game.getStatus()).isEqualTo(FormulaStatus.PASSED);
    }

    @Test
    void 기회_6번을_다_틀리면_실패한다() {
        for (int i = 0; i < 6; i++) {
            game.guess("12/2=6");
        }
        assertThat(game.getStatus()).isEqualTo(FormulaStatus.FAILED);
        assertThat(game.getRemainingGuesses()).isZero();
    }

    @Test
    void 참이_아닌_등식은_기회를_쓰지_않는다() {
        assertThatThrownBy(() -> game.guess("3*4=13"))
                .isInstanceOf(InvalidEquationException.class)
                .hasMessage("등식이 참이 아닙니다. 왼쪽은 12입니다");
        assertThat(game.getRemainingGuesses()).isEqualTo(6);
    }

    @Test
    void 칸_수가_다르면_기회를_쓰지_않는다() {
        assertThatThrownBy(() -> game.guess("2+3=5"))
                .isInstanceOf(InvalidEquationException.class)
                .hasMessage("6칸을 모두 채워야 합니다");
        assertThat(game.getRemainingGuesses()).isEqualTo(6);
    }

    @Test
    void 끝난_게임은_추측할_수_없다() {
        game.guess("3*4=12");

        assertThatThrownBy(() -> game.guess("4*3=12"))
                .isInstanceOf(GameStateException.class)
                .hasMessage("이미 끝난 게임입니다");
    }

    @Test
    void 정답은_게임이_끝난_뒤에만_알려준다() {
        game.guess("4*3=12");
        assertThat(game.getRevealedAnswer()).isNull();

        for (int i = 0; i < 5; i++) {
            game.guess("12/2=6");
        }
        assertThat(game.getRevealedAnswer()).isEqualTo("3*4=12");
    }
}
