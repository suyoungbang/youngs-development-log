package com.youngs.devilsignup.memorypoker;

import static com.youngs.devilsignup.poker.TestCards.cards;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.youngs.devilsignup.common.GameStateException;
import com.youngs.devilsignup.poker.Board;
import com.youngs.devilsignup.poker.Card;
import com.youngs.devilsignup.poker.HandRank;

class MemoryPokerGameTest {

    // 공개 카드 2S 7H KD.
    // 0번 3S + 2번 4S → 하이카드, 0번 3S + 1번 3H → 원페어, 14번 7D + 15번 KC → 투페어
    static final Board BOARD = new Board(
            cards("3S 3H 4S 4H 5S 5H 6S 6H 8S 8H 9S 9H 10S 10H 7D KC"),
            cards("2S 7H KD"));

    private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 8, 12, 0, 0);
    private static final LocalDateTime AFTER_MEMORIZING = CREATED_AT.plusSeconds(20);

    @Test
    void 새_게임은_외우는_중이고_기회가_3번이다() {
        MemoryPokerGame game = new MemoryPokerGame(Difficulty.EASY, BOARD, CREATED_AT);

        assertThat(game.getStatus()).isEqualTo(GameStatus.MEMORIZING);
        assertThat(game.getRemainingAttempts()).isEqualTo(3);
    }

    @ParameterizedTest(name = "{0} → {1}, 미리보기 {2}")
    @CsvSource({
            "EASY,   ONE_PAIR, false",
            "NORMAL, TWO_PAIR, true",
            "HARD,   TWO_PAIR, false",
    })
    void 난이도마다_통과_조건과_미리보기가_다르다(Difficulty difficulty, HandRank target, boolean preview) {
        MemoryPokerGame game = new MemoryPokerGame(difficulty, BOARD, CREATED_AT);

        assertThat(difficulty.target()).isEqualTo(target);
        assertThat(game.getPreviewCard()).isEqualTo(preview ? Card.fromCode("2S") : null);
    }

    @Test
    void 외우는_20초가_지나기_전에는_공개_카드를_받을_수_없다() {
        MemoryPokerGame game = new MemoryPokerGame(Difficulty.EASY, BOARD, CREATED_AT);

        assertThatThrownBy(() -> game.reveal(AFTER_MEMORIZING.minusNanos(1)))
                .isInstanceOf(GameStateException.class);
        assertThat(game.getStatus()).isEqualTo(GameStatus.MEMORIZING);
    }

    @Test
    void 외우는_시간이_지나면_공개_카드를_받고_고르는_단계가_된다() {
        MemoryPokerGame game = new MemoryPokerGame(Difficulty.EASY, BOARD, CREATED_AT);

        game.reveal(AFTER_MEMORIZING);

        assertThat(game.getStatus()).isEqualTo(GameStatus.PLAYING);
        assertThat(game.getRevealedAt()).isEqualTo(AFTER_MEMORIZING);
    }

    @Test
    void 공개_카드를_다시_받아도_에러가_아니고_처음_시각이_그대로다() {
        MemoryPokerGame game = new MemoryPokerGame(Difficulty.EASY, BOARD, CREATED_AT);
        game.reveal(AFTER_MEMORIZING);

        game.reveal(AFTER_MEMORIZING.plusSeconds(5));

        assertThat(game.getStatus()).isEqualTo(GameStatus.PLAYING);
        assertThat(game.getRevealedAt()).isEqualTo(AFTER_MEMORIZING);
    }

    @Test
    void 공개_카드를_받기_전에는_고를_수_없다() {
        MemoryPokerGame game = new MemoryPokerGame(Difficulty.EASY, BOARD, CREATED_AT);

        assertThatThrownBy(() -> game.attempt(0, 1, AFTER_MEMORIZING))
                .isInstanceOf(GameStateException.class);
    }

    @Test
    void 통과_조건_이상을_고르면_통과한다() {
        MemoryPokerGame game = revealedGame(Difficulty.EASY);

        MemoryPokerAttempt attempt = game.attempt(0, 1, AFTER_MEMORIZING.plusSeconds(3));

        assertThat(attempt.getAttemptNumber()).isEqualTo(1);
        assertThat(attempt.getHandRank()).isEqualTo(HandRank.ONE_PAIR);
        assertThat(attempt.isPassed()).isTrue();
        assertThat(game.getStatus()).isEqualTo(GameStatus.PASSED);
    }

    @Test
    void 통과_조건보다_높은_족보도_통과한다() {
        MemoryPokerGame game = revealedGame(Difficulty.EASY);

        MemoryPokerAttempt attempt = game.attempt(14, 15, AFTER_MEMORIZING.plusSeconds(3));

        assertThat(attempt.getHandRank()).isEqualTo(HandRank.TWO_PAIR);
        assertThat(game.getStatus()).isEqualTo(GameStatus.PASSED);
    }

    @Test
    void 통과_조건에_못_미치면_기회가_줄고_계속_고른다() {
        MemoryPokerGame game = revealedGame(Difficulty.NORMAL);

        MemoryPokerAttempt attempt = game.attempt(0, 1, AFTER_MEMORIZING.plusSeconds(3));

        assertThat(attempt.getHandRank()).isEqualTo(HandRank.ONE_PAIR);
        assertThat(attempt.isPassed()).isFalse();
        assertThat(game.getStatus()).isEqualTo(GameStatus.PLAYING);
        assertThat(game.getRemainingAttempts()).isEqualTo(2);
    }

    @Test
    void 세_번_모두_못_미치면_실패한다() {
        MemoryPokerGame game = revealedGame(Difficulty.NORMAL);

        game.attempt(0, 1, AFTER_MEMORIZING.plusSeconds(3));
        game.attempt(0, 2, AFTER_MEMORIZING.plusSeconds(6));
        game.attempt(0, 14, AFTER_MEMORIZING.plusSeconds(9));

        assertThat(game.getStatus()).isEqualTo(GameStatus.FAILED);
        assertThat(game.getRemainingAttempts()).isZero();
        assertThat(game.getAttempts()).extracting(MemoryPokerAttempt::getAttemptNumber).containsExactly(1, 2, 3);
    }

    @Test
    void 세_번째에_통과해도_통과다() {
        MemoryPokerGame game = revealedGame(Difficulty.NORMAL);

        game.attempt(0, 1, AFTER_MEMORIZING.plusSeconds(3));
        game.attempt(0, 2, AFTER_MEMORIZING.plusSeconds(6));
        game.attempt(14, 15, AFTER_MEMORIZING.plusSeconds(9));

        assertThat(game.getStatus()).isEqualTo(GameStatus.PASSED);
    }

    @Test
    void 끝난_게임에서는_더_고를_수_없다() {
        MemoryPokerGame passed = revealedGame(Difficulty.EASY);
        passed.attempt(0, 1, AFTER_MEMORIZING.plusSeconds(3));

        MemoryPokerGame failed = revealedGame(Difficulty.NORMAL);
        failed.attempt(0, 1, AFTER_MEMORIZING.plusSeconds(3));
        failed.attempt(0, 2, AFTER_MEMORIZING.plusSeconds(6));
        failed.attempt(0, 14, AFTER_MEMORIZING.plusSeconds(9));

        assertThatThrownBy(() -> passed.attempt(14, 15, AFTER_MEMORIZING.plusSeconds(12)))
                .isInstanceOf(GameStateException.class);
        assertThatThrownBy(() -> failed.attempt(14, 15, AFTER_MEMORIZING.plusSeconds(12)))
                .isInstanceOf(GameStateException.class);
    }

    @Test
    void 잘못된_위치를_고르면_에러이고_기회는_그대로다() {
        MemoryPokerGame game = revealedGame(Difficulty.EASY);

        assertThatThrownBy(() -> game.attempt(5, 5, AFTER_MEMORIZING.plusSeconds(3)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> game.attempt(0, 16, AFTER_MEMORIZING.plusSeconds(3)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(game.getRemainingAttempts()).isEqualTo(3);
    }

    private static MemoryPokerGame revealedGame(Difficulty difficulty) {
        MemoryPokerGame game = new MemoryPokerGame(difficulty, BOARD, CREATED_AT);
        game.reveal(AFTER_MEMORIZING);
        return game;
    }
}
